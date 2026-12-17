package com.example.petcareweb.repos;

import com.example.petcareweb.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepo extends JpaRepository<Message, Integer> {
    List<Message> findByReservation_IdOrderByDateCreated(int reservationId);
}
