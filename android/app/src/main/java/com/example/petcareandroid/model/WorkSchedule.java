package com.example.petcareandroid.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkSchedule {
    private int id;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxPets;
    private List<WorkBreak> breaks = new ArrayList<>();

    @Override
    public String toString() {
        return dayOfWeek + " " + startTime + "-" + endTime + " (max " + maxPets + ", pertraukų: " + breaks.size() + ")";
    }
}
