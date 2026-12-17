package com.example.petcareweb.controllers;

import com.example.petcareweb.model.Message;
import com.example.petcareweb.model.Reservation;
import com.example.petcareweb.model.Review;
import com.example.petcareweb.model.User;
import com.example.petcareweb.repos.MessageRepo;
import com.example.petcareweb.repos.ReservationRepo;
import com.example.petcareweb.utils.TokenStore;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@RestController
public class MessageController {
    @Autowired
    private MessageRepo messageRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private TokenStore tokenStore;

    @GetMapping(value = "/api/reservations/{id}/messages")
    @ResponseBody
    public List<Message> getMessages(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Reservation reservation = reservationRepo.findById(id).orElse(null);
        List<Message> messages = new ArrayList<>();
        if (reservation == null || !ReservationController.isParticipant(user, reservation)) return messages;
        for (Message message : messageRepo.findByReservation_IdOrderByDateCreated(id)) {
            if (!(message instanceof Review)) messages.add(message);
        }
        return messages;
    }

    @PostMapping(value = "/api/messages")
    @ResponseBody
    public Message sendMessage(@RequestHeader("Authorization") String token, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        Properties properties = new Gson().fromJson(info, Properties.class);
        Reservation reservation = reservationRepo.findById(Integer.parseInt(properties.getProperty("reservationId"))).orElse(null);
        if (reservation == null || !ReservationController.isParticipant(user, reservation)) return null;
        Message message = new Message();
        message.setSender(user);
        message.setReservation(reservation);
        message.setMessageBody(properties.getProperty("messageBody"));
        message.setDateCreated(LocalDateTime.now());
        return messageRepo.save(message);
    }

    @PutMapping(value = "/api/messages/{id}")
    @ResponseBody
    public Message editMessage(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        Message message = messageRepo.findById(id).orElse(null);
        if (user == null || message == null || message.getSender().getId() != user.getId()) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        message.setMessageBody(properties.getProperty("messageBody"));
        message.setEdited(true);
        return messageRepo.save(message);
    }

    @DeleteMapping(value = "/api/messages/{id}")
    @ResponseBody
    public String deleteMessage(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Message message = messageRepo.findById(id).orElse(null);
        if (user == null || message == null || message instanceof Review || message.getSender().getId() != user.getId()) {
            return "Error";
        }
        messageRepo.delete(message);
        return "OK";
    }

    @PutMapping(value = "/api/messages/{id}/read")
    @ResponseBody
    public Message readMessage(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Message message = messageRepo.findById(id).orElse(null);
        if (message == null || !ReservationController.isParticipant(user, message.getReservation())) return null;
        if (message.getSender().getId() != user.getId() && message.getReadAt() == null) {
            message.setReadAt(LocalDateTime.now());
            messageRepo.save(message);
        }
        return message;
    }
}
