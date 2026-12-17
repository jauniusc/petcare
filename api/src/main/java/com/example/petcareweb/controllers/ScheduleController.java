package com.example.petcareweb.controllers;

import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.UnavailablePeriodRepo;
import com.example.petcareweb.repos.WorkScheduleRepo;
import com.example.petcareweb.utils.ScheduleData;
import com.example.petcareweb.utils.TokenStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class ScheduleController {
    @Autowired
    private WorkScheduleRepo workScheduleRepo;
    @Autowired
    private UnavailablePeriodRepo unavailablePeriodRepo;
    @Autowired
    private TokenStore tokenStore;

    @GetMapping(value = "/api/schedule/my")
    @ResponseBody
    public ScheduleData getMySchedule(@RequestHeader("Authorization") String token) {
        User user = tokenStore.getUser(token);
        ScheduleData data = new ScheduleData();
        if (!(user instanceof Employee)) return data;
        data.setWorkSchedules(workScheduleRepo.findByEmployee_Id(user.getId()));
        data.setUnavailablePeriods(unavailablePeriodRepo.findByEmployee_Id(user.getId()));
        return data;
    }

    @PutMapping(value = "/api/schedule/my")
    @ResponseBody
    public ScheduleData saveMySchedule(@RequestHeader("Authorization") String token, @RequestBody ScheduleData data) {
        User user = tokenStore.getUser(token);
        if (!(user instanceof Employee)) return null;
        Employee employee = (Employee) user;
        workScheduleRepo.deleteAll(workScheduleRepo.findByEmployee_Id(employee.getId()));
        unavailablePeriodRepo.deleteAll(unavailablePeriodRepo.findByEmployee_Id(employee.getId()));
        for (WorkSchedule schedule : data.getWorkSchedules()) {
            schedule.setId(0);
            schedule.setEmployee(employee);
            for (WorkBreak workBreak : schedule.getBreaks()) {
                workBreak.setId(0);
                workBreak.setWorkSchedule(schedule);
            }
            workScheduleRepo.save(schedule);
        }
        for (UnavailablePeriod period : data.getUnavailablePeriods()) {
            period.setId(0);
            period.setEmployee(employee);
            unavailablePeriodRepo.save(period);
        }
        return getMySchedule(token);
    }
}
