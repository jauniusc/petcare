package com.example.petcareweb.utils;

import com.example.petcareweb.controllers.UserController;
import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.ReservationRepo;
import com.example.petcareweb.repos.UnavailablePeriodRepo;
import com.example.petcareweb.repos.WorkScheduleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class CalendarHelper {
    @Autowired
    private WorkScheduleRepo workScheduleRepo;
    @Autowired
    private UnavailablePeriodRepo unavailablePeriodRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private UserController userController;

    public List<FreeSlot> getFreeSlots(Service service, LocalDate date) {
        List<FreeSlot> freeSlots = new ArrayList<>();
        for (Employee caregiver : service.getAssignedCaregivers()) {
            WorkSchedule schedule = null;
            for (WorkSchedule workSchedule : workScheduleRepo.findByEmployee_Id(caregiver.getId())) {
                if (workSchedule.getDayOfWeek() == date.getDayOfWeek()) schedule = workSchedule;
            }
            List<UnavailablePeriod> periods = new ArrayList<>(unavailablePeriodRepo.findByService_Id(service.getId()));
            periods.addAll(unavailablePeriodRepo.findByEmployee_Id(caregiver.getId()));
            List<Reservation> reservations = reservationRepo.findByCaregiver_IdAndStatusNot(caregiver.getId(), ReservationStatus.CANCELLED);
            double rating = userController.getRating(caregiver.getId());
            for (FreeSlot slot : CalendarUtils.getFreeSlots(caregiver, service, date, schedule, periods, reservations)) {
                slot.setCaregiverRating(rating);
                freeSlots.add(slot);
            }
        }
        return freeSlots;
    }

    public boolean isFree(Service service, int caregiverId, java.time.LocalDateTime start) {
        for (FreeSlot slot : getFreeSlots(service, start.toLocalDate())) {
            if (slot.getCaregiver().getId() == caregiverId && slot.getStart().equals(start)) return true;
        }
        return false;
    }
}
