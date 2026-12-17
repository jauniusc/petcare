package com.example.petcareandroid.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Company {
    private int id;
    private String name;
    private String city;

    @Override
    public String toString() {
        return name + " (" + city + ")";
    }
}
