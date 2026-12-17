package com.example.petcare.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected int id;
    @ManyToOne
    protected User sender;
    @ManyToOne
    protected Reservation reservation;
    protected String messageBody;
    protected LocalDateTime dateCreated;
    protected LocalDateTime readAt;
    protected boolean edited;

    @Override
    public String toString() {
        return sender + " " + dateCreated + (edited ? " (redaguota)" : "") + ": " + messageBody;
    }
}
