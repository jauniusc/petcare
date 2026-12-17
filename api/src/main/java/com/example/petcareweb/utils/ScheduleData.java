package com.example.petcareweb.utils;

import com.example.petcareweb.model.UnavailablePeriod;
import com.example.petcareweb.model.WorkSchedule;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ScheduleData {
    private List<WorkSchedule> workSchedules = new ArrayList<>();
    private List<UnavailablePeriod> unavailablePeriods = new ArrayList<>();
}
