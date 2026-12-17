package com.example.petcare.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected int id;
    @Column(unique = true)
    protected String username;
    protected String password;
    protected String name;
    protected String surname;
    protected boolean isAdmin;
    protected boolean blocked;
    @Transient
    protected String token;

    @Override
    public String toString() {
        return name + " " + surname;
    }
}
