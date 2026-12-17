package com.example.petcareweb.repos;

import com.example.petcareweb.model.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkScheduleRepo extends JpaRepository<WorkSchedule, Integer> {
    List<WorkSchedule> findByEmployee_Id(int employeeId);
}
