package com.example.petcareweb.controllers;

import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.ReservationRepo;
import com.example.petcareweb.repos.ReviewRepo;
import com.example.petcareweb.utils.TokenStore;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Properties;

@RestController
public class ReviewController {
    @Autowired
    private ReviewRepo reviewRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private TokenStore tokenStore;

    @PostMapping(value = "/api/reviews")
    @ResponseBody
    public String createReview(@RequestHeader("Authorization") String token, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        Properties properties = new Gson().fromJson(info, Properties.class);
        Reservation reservation = reservationRepo.findById(Integer.parseInt(properties.getProperty("reservationId"))).orElse(null);
        if (user == null || reservation == null) return "Error";
        int rating = Integer.parseInt(properties.getProperty("rating"));

        if (reservation.getStatus() != ReservationStatus.COMPLETED) return "Rezervacija dar neužbaigta";
        if (rating < 1 || rating > 5) return "Įvertinimas turi būti nuo 1 iki 5";
        if (reviewRepo.existsByReservation_IdAndSender_Id(reservation.getId(), user.getId())) return "Jau palikote atsiliepimą";

        Review review = new Review();
        if (reservation.getClient().getId() == user.getId()) {
            if ("COMPANY".equals(properties.getProperty("target"))) {
                review.setTargetUser(reservation.getService().getCompany());
            } else {
                review.setTargetUser(reservation.getCaregiver());
            }
        } else if (reservation.getCaregiver().getId() == user.getId()) {
            review.setTargetUser(reservation.getClient());
        } else {
            return "Galima vertinti tik dalyvavus rezervacijoje";
        }
        review.setSender(user);
        review.setReservation(reservation);
        review.setRating(rating);
        review.setMessageBody(properties.getProperty("messageBody"));
        review.setDateCreated(LocalDateTime.now());
        reviewRepo.save(review);
        return "OK";
    }
}
