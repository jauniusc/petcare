package com.example.petcareandroid.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Service {
    private int id;
    private String title;
    private String description;
    private String serviceType;
    private double price;
    private int durationMinutes;
    private String serviceLocation;
    private boolean temporarilyUnavailable;
    private String maxPetSize;
    private List<String> allowedSpecies;
    private Company company;

    @Override
    public String toString() {
        return title + " - " + price + " EUR, " + durationMinutes + " min. (" + company + ")";
    }
}
