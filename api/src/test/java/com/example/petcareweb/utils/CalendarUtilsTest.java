package com.example.petcareweb.utils;

import com.example.petcareweb.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarUtilsTest {

    // A Monday at least a week ahead, so no slot is filtered out for being in the past
    private final LocalDate day = LocalDate.now().plusWeeks(1).with(TemporalAdjusters.next(DayOfWeek.MONDAY));

    private Employee caregiver;
    private Service service;
    private WorkSchedule schedule;

    @BeforeEach
    void setUp() {
        caregiver = new Employee();
        caregiver.setId(1);

        service = new Service();
        service.setDurationMinutes(60);
        service.setActive(true);

        schedule = new WorkSchedule();
        schedule.setDayOfWeek(DayOfWeek.MONDAY);
        schedule.setStartTime(LocalTime.of(9, 0));
        schedule.setEndTime(LocalTime.of(17, 0));
        schedule.setMaxPets(1);
    }

    private List<LocalTime> slotStarts(List<UnavailablePeriod> periods, List<Reservation> reservations) {
        return CalendarUtils.getFreeSlots(caregiver, service, day, schedule, periods, reservations)
                .stream().map(slot -> slot.getStart().toLocalTime()).toList();
    }

    private List<LocalTime> slotStarts() {
        return slotStarts(new ArrayList<>(), new ArrayList<>());
    }

    private Reservation reservation(int fromHour, int toHour) {
        Reservation reservation = new Reservation();
        reservation.setStartTime(day.atTime(fromHour, 0));
        reservation.setEndTime(day.atTime(toHour, 0));
        return reservation;
    }

    @Test
    void wholeWorkingDayIsSplitIntoSlotsOfServiceLength() {
        assertThat(slotStarts()).containsExactly(
                LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0),
                LocalTime.of(13, 0), LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0));
    }

    @Test
    void slotMustEndBeforeWorkingDayEnds() {
        schedule.setEndTime(LocalTime.of(10, 30));

        assertThat(slotStarts()).containsExactly(LocalTime.of(9, 0));
    }

    @Test
    void breakRemovesOverlappingSlot() {
        WorkBreak lunch = new WorkBreak();
        lunch.setBreakStart(LocalTime.of(12, 0));
        lunch.setBreakEnd(LocalTime.of(13, 0));
        schedule.getBreaks().add(lunch);

        assertThat(slotStarts()).doesNotContain(LocalTime.of(12, 0)).hasSize(7);
    }

    @Test
    void reservedSlotIsNotFreeWhenCaregiverTakesOnePetAtATime() {
        assertThat(slotStarts(new ArrayList<>(), List.of(reservation(10, 11))))
                .doesNotContain(LocalTime.of(10, 0)).hasSize(7);
    }

    @Test
    void reservedSlotStaysFreeWhileCaregiverHasCapacityLeft() {
        schedule.setMaxPets(2);

        assertThat(slotStarts(new ArrayList<>(), List.of(reservation(10, 11))))
                .contains(LocalTime.of(10, 0)).hasSize(8);
        assertThat(slotStarts(new ArrayList<>(), List.of(reservation(10, 11), reservation(10, 11))))
                .doesNotContain(LocalTime.of(10, 0));
    }

    @Test
    void vacationBlocksTheWholeDay() {
        UnavailablePeriod vacation = new UnavailablePeriod();
        vacation.setType(UnavailabilityType.VACATION);
        vacation.setDateFrom(day.minusDays(1).atStartOfDay());
        vacation.setDateTo(day.plusDays(1).atStartOfDay());

        assertThat(slotStarts(List.of(vacation), new ArrayList<>())).isEmpty();
    }

    @Test
    void noSlotsWithoutScheduleOrForUnavailableService() {
        assertThat(CalendarUtils.getFreeSlots(caregiver, service, day, null, List.of(), List.of())).isEmpty();

        service.setTemporarilyUnavailable(true);
        assertThat(slotStarts()).isEmpty();

        service.setTemporarilyUnavailable(false);
        service.setActive(false);
        assertThat(slotStarts()).isEmpty();
    }

    @Test
    void noSlotsInThePast() {
        List<FreeSlot> slots = CalendarUtils.getFreeSlots(caregiver, service, LocalDate.now().minusDays(1),
                schedule, List.of(), List.of());

        assertThat(slots).isEmpty();
    }

    @Test
    void touchingIntervalsDoNotOverlap() {
        LocalDateTime nine = day.atTime(9, 0);
        LocalDateTime ten = day.atTime(10, 0);
        LocalDateTime eleven = day.atTime(11, 0);

        assertThat(CalendarUtils.overlaps(nine, ten, ten, eleven)).isFalse();
        assertThat(CalendarUtils.overlaps(nine, eleven, ten, eleven)).isTrue();
    }
}
