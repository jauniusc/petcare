package com.example.petcare.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class WorkBreak {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    private WorkSchedule workSchedule;
    private LocalTime breakStart;
    private LocalTime breakEnd;

    @Override
    public String toString() {
        return breakStart + "-" + breakEnd;
    }
}
