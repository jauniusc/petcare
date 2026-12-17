package com.example.petcareweb.utils;

import com.example.petcareweb.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CalendarUtils {

    public static List<FreeSlot> getFreeSlots(Employee caregiver, Service service, LocalDate date,
                                              WorkSchedule schedule, List<UnavailablePeriod> periods,
                                              List<Reservation> reservations) {
        List<FreeSlot> freeSlots = new ArrayList<>();
        if (schedule == null) return freeSlots;
        if (service.getDurationMinutes() <= 0) return freeSlots;
        if (!service.isActive() || service.isTemporarilyUnavailable()) return freeSlots;

        LocalDateTime start = date.atTime(schedule.getStartTime());
        LocalDateTime workEnd = date.atTime(schedule.getEndTime());

        while (!start.plusMinutes(service.getDurationMinutes()).isAfter(workEnd)) {
            LocalDateTime end = start.plusMinutes(service.getDurationMinutes());
            boolean free = true;
            if (start.isBefore(LocalDateTime.now())) {
                free = false;
            }

            for (WorkBreak workBreak : schedule.getBreaks()) {
                if (overlaps(start, end, date.atTime(workBreak.getBreakStart()), date.atTime(workBreak.getBreakEnd()))) {
                    free = false;
                }
            }
            for (UnavailablePeriod period : periods) {
                if (overlaps(start, end, period.getDateFrom(), period.getDateTo())) {
                    free = false;
                }
            }
            int petsAtSameTime = 0;
            for (Reservation reservation : reservations) {
                if (overlaps(start, end, reservation.getStartTime(), reservation.getEndTime())) {
                    petsAtSameTime++;
                }
            }
            if (petsAtSameTime >= schedule.getMaxPets()) {
                free = false;
            }

            if (free) {
                freeSlots.add(new FreeSlot(start, end, caregiver));
            }
            start = end;
        }
        return freeSlots;
    }

    public static boolean overlaps(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
