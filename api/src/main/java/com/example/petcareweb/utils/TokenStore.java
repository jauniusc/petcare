package com.example.petcareweb.utils;

import com.example.petcareweb.model.User;
import com.example.petcareweb.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class TokenStore {
    private final Map<String, Integer> tokens = new HashMap<>();

    @Autowired
    private UserRepo userRepo;

    public String createToken(User user) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, user.getId());
        return token;
    }

    public User getUser(String token) {
        Integer userId = tokens.get(token);
        if (userId == null) return null;
        User user = userRepo.findById(userId).orElse(null);
        if (user == null || user.isBlocked()) return null;
        return user;
    }
}
