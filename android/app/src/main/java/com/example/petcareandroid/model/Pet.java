package com.example.petcareandroid.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Pet {
    private int id;
    private String name;
    private String species;
    private String size;

    @Override
    public String toString() {
        return name + " (" + species + ", " + size + ")";
    }
}
