package com.example.petcareweb.repos;

import com.example.petcareweb.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepo extends JpaRepository<Incident, Integer> {
    List<Incident> findByReservation_Id(int reservationId);
}
