package com.example.petcareweb.controllers;

import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.ClientRepo;
import com.example.petcareweb.repos.ReviewRepo;
import com.example.petcareweb.repos.UserRepo;
import com.example.petcareweb.utils.TokenStore;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Properties;

@RestController
public class UserController {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private ReviewRepo reviewRepo;
    @Autowired
    private ClientRepo clientRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TokenStore tokenStore;

    @PostMapping(value = "/api/validateUser")
    @ResponseBody
    public User validateUser(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        User user = userRepo.findByUsername(properties.getProperty("username"));
        if (user == null || !passwordEncoder.matches(properties.getProperty("password"), user.getPassword())) {
            return null;
        }
        if (user.isBlocked()) return null;
        if (!(user instanceof Client) && !(user instanceof Employee)) return null;
        user.setToken(tokenStore.createToken(user));
        return user;
    }

    @PostMapping(value = "/api/clients")
    @ResponseBody
    public Client createClient(@RequestBody String info) {
        Properties properties = new Gson().fromJson(info, Properties.class);
        String username = properties.getProperty("username", "").trim();
        String password = properties.getProperty("password", "");
        String name = properties.getProperty("name", "").trim();
        String surname = properties.getProperty("surname", "").trim();
        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || surname.isEmpty()) return null;
        if (userRepo.findByUsername(username) != null) return null;

        Client client = new Client();
        client.setUsername(username);
        client.setPassword(passwordEncoder.encode(password));
        client.setName(name);
        client.setSurname(surname);
        return clientRepo.save(client);
    }

    @GetMapping(value = "/api/users/{id}/rating")
    @ResponseBody
    public double getRating(@PathVariable int id) {
        List<Review> reviews = reviewRepo.findByTargetUser_IdAndActiveTrue(id);
        if (reviews.isEmpty()) return 0;
        double sum = 0;
        for (Review review : reviews) sum += review.getRating();
        return Math.round(sum / reviews.size() * 10) / 10.0;
    }
}
