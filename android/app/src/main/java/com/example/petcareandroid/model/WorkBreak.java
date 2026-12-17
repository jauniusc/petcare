package com.example.petcareandroid.model;

import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkBreak {
    private int id;
    private LocalTime breakStart;
    private LocalTime breakEnd;

    @Override
    public String toString() {
        return breakStart + " - " + breakEnd;
    }
}
