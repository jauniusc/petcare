package com.example.petcareandroid.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    private int id;
    private String name;
    private String surname;
    private String role;
    private String token;

    @Override
    public String toString() {
        return name + (surname != null ? " " + surname : "");
    }
}
