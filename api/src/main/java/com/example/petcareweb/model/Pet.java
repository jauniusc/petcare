package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    @Enumerated(EnumType.STRING)
    private PetSpecies species;
    @Enumerated(EnumType.STRING)
    private PetSize size;
    @JsonIgnore
    @ManyToOne
    private Client owner;

    @Override
    public String toString() {
        return name + " (" + species + ", " + size + ")";
    }
}
