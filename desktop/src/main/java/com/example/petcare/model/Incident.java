package com.example.petcare.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    private Reservation reservation;
    private String incidentMessage;
    private LocalDateTime regDate;

    @Override
    public String toString() {
        return regDate + ": " + incidentMessage;
    }
}
