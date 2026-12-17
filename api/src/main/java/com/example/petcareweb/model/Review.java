package com.example.petcareweb.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Review extends Message {
    @ManyToOne
    private User targetUser;
    private int rating;
    private boolean active = true;

    @Override
    public String toString() {
        return sender + " -> " + targetUser + ": " + rating + "/5 " + messageBody + (active ? "" : " [neaktyvus]");
    }
}
