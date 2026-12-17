package com.example.petcareandroid.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UnavailablePeriod {
    private int id;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String type;

    @Override
    public String toString() {
        return type + ": " + dateFrom.toString().replace("T", " ") + " - " + dateTo.toString().replace("T", " ");
    }
}
