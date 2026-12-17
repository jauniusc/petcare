package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;
    private double price;
    private int durationMinutes;
    @Enumerated(EnumType.STRING)
    private ServiceLocation serviceLocation;
    private boolean temporarilyUnavailable;
    private boolean active = true;
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private List<PetSpecies> allowedSpecies = new ArrayList<>();
    @Enumerated(EnumType.STRING)
    private PetSize maxPetSize;
    @ManyToOne
    private Company company;
    @JsonIgnore
    @ManyToMany
    private List<Employee> assignedCaregivers = new ArrayList<>();

    @Override
    public String toString() {
        return title + " " + price + " EUR" + (active ? "" : " [neaktyvi]");
    }
}
