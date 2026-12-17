package com.example.petcareandroid.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Reservation {
    private int id;
    private User client;
    private Pet pet;
    private Service service;
    private User caregiver;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private String performedActions;
    private Double distanceKm;
    private boolean fed;

    @Override
    public String toString() {
        return service.getTitle() + " " + startTime + " [" + status + "]";
    }
}
