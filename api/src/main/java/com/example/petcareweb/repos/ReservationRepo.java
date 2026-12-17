package com.example.petcareweb.repos;

import com.example.petcareweb.model.Reservation;
import com.example.petcareweb.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepo extends JpaRepository<Reservation, Integer> {
    List<Reservation> findByClient_Id(int clientId);
    List<Reservation> findByCaregiver_Id(int caregiverId);
    List<Reservation> findByCaregiver_IdAndStatusNot(int caregiverId, ReservationStatus status);
    long countByService_Id(int serviceId);
    long countByPet_Id(int petId);
    List<Reservation> findByPet_IdAndStatusNot(int petId, ReservationStatus status);
}
