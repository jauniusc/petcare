package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@JsonIgnoreProperties({"username", "password", "admin", "blocked", "hibernateLazyInitializer"})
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

    public String getRole() {
        if (this instanceof Client) return "Client";
        if (this instanceof Employee) return "Employee";
        if (this instanceof Company) return "Company";
        return "Admin";
    }

    @Override
    public String toString() {
        return name + " " + surname;
    }
}
