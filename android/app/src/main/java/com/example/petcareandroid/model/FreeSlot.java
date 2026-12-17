package com.example.petcareandroid.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FreeSlot {
    private LocalDateTime start;
    private LocalDateTime end;
    private User caregiver;
    private double caregiverRating;

    @Override
    public String toString() {
        String rating = caregiverRating == 0 ? "atsiliepimų dar nėra" : "įvertinimas " + caregiverRating;
        return start.toLocalTime() + " - " + end.toLocalTime() + " (" + caregiver + ", " + rating + ")";
    }
}
