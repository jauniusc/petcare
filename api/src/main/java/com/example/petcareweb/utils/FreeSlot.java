package com.example.petcareweb.utils;

import com.example.petcareweb.model.Employee;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class FreeSlot {
    private LocalDateTime start;
    private LocalDateTime end;
    private Employee caregiver;
    @Setter
    private double caregiverRating;

    public FreeSlot(LocalDateTime start, LocalDateTime end, Employee caregiver) {
        this.start = start;
        this.end = end;
        this.caregiver = caregiver;
    }

    @Override
    public String toString() {
        return start.toLocalTime() + "-" + end.toLocalTime() + " " + caregiver;
    }
}
