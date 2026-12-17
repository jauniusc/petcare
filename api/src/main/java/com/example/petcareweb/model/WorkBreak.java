package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @JsonIgnore
    @ManyToOne
    private WorkSchedule workSchedule;
    private LocalTime breakStart;
    private LocalTime breakEnd;

    @Override
    public String toString() {
        return breakStart + "-" + breakEnd;
    }
}
