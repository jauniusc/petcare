package com.example.petcare.utils;

import com.example.petcare.model.Employee;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class FreeSlot {
    private LocalDateTime start;
    private LocalDateTime end;
    private Employee caregiver;
    @Override
    public String toString() {
        return start.toLocalTime() + "-" + end.toLocalTime() + " " + caregiver;
    }
}