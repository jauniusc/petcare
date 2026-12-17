package com.example.petcareweb.controllers;

import com.example.petcareweb.model.Client;
import com.example.petcareweb.model.Pet;
import com.example.petcareweb.model.User;
import com.example.petcareweb.repos.PetRepo;
import com.example.petcareweb.repos.ReservationRepo;
import com.example.petcareweb.utils.TokenStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class PetController {
    @Autowired
    private PetRepo petRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private TokenStore tokenStore;

    @GetMapping(value = "/api/pets/my")
    @ResponseBody
    public List<Pet> getMyPets(@RequestHeader("Authorization") String token) {
        User user = tokenStore.getUser(token);
        if (!(user instanceof Client)) return new ArrayList<>();
        return petRepo.findByOwner_Id(user.getId());
    }

    @PostMapping(value = "/api/pets")
    @ResponseBody
    public Pet createPet(@RequestHeader("Authorization") String token, @RequestBody Pet pet) {
        User user = tokenStore.getUser(token);
        if (!(user instanceof Client)) return null;
        pet.setOwner((Client) user);
        return petRepo.save(pet);
    }

    @PutMapping(value = "/api/pets/{id}")
    @ResponseBody
    public Pet updatePet(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody Pet data) {
        User user = tokenStore.getUser(token);
        Pet pet = petRepo.findById(id).orElse(null);
        if (user == null || pet == null || pet.getOwner().getId() != user.getId()) return null;
        pet.setName(data.getName());
        pet.setSpecies(data.getSpecies());
        pet.setSize(data.getSize());
        return petRepo.save(pet);
    }

    @DeleteMapping(value = "/api/pets/{id}")
    @ResponseBody
    public String deletePet(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Pet pet = petRepo.findById(id).orElse(null);
        if (user == null || pet == null || pet.getOwner().getId() != user.getId()) return "Error";
        if (reservationRepo.countByPet_Id(id) > 0) return "Gyvūnas turi rezervacijų";
        petRepo.delete(pet);
        return "OK";
    }
}
