package com.example.petcareandroid.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Incident {
    private int id;
    private String incidentMessage;
    private LocalDateTime regDate;

    @Override
    public String toString() {
        return regDate.toLocalDate() + " " + regDate.toLocalTime() + ": " + incidentMessage;
    }
}
