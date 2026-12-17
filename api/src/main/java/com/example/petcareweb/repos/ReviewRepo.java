package com.example.petcareweb.repos;

import com.example.petcareweb.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepo extends JpaRepository<Review, Integer> {
    List<Review> findByTargetUser_IdAndActiveTrue(int targetUserId);
    boolean existsByReservation_IdAndSender_Id(int reservationId, int senderId);
}
