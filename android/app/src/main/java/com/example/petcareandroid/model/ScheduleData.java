package com.example.petcareandroid.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScheduleData {
    private List<WorkSchedule> workSchedules = new ArrayList<>();
    private List<UnavailablePeriod> unavailablePeriods = new ArrayList<>();
}
