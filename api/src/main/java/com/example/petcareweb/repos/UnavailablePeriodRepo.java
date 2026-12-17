package com.example.petcareweb.repos;

import com.example.petcareweb.model.UnavailablePeriod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnavailablePeriodRepo extends JpaRepository<UnavailablePeriod, Integer> {
    List<UnavailablePeriod> findByEmployee_Id(int employeeId);
    List<UnavailablePeriod> findByService_Id(int serviceId);
}
