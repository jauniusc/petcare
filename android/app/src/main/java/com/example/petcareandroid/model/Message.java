package com.example.petcareandroid.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Message {
    private int id;
    private User sender;
    private String messageBody;
    private LocalDateTime dateCreated;
    private LocalDateTime readAt;
    private boolean edited;

    @Override
    public String toString() {
        return sender + " " + dateCreated.toLocalDate() + " " + dateCreated.toLocalTime()
                + (edited ? " (redaguota)" : "") + "\n" + messageBody;
    }
}
