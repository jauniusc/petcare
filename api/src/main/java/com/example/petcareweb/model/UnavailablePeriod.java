package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class UnavailablePeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @JsonIgnore
    @ManyToOne
    private Employee employee;
    @JsonIgnore
    @ManyToOne
    private Service service;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    @Enumerated(EnumType.STRING)
    private UnavailabilityType type;

    @Override
    public String toString() {
        return type + ": " + dateFrom + " - " + dateTo;
    }
}
