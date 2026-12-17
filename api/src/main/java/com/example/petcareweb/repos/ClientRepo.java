package com.example.petcareweb.repos;

import com.example.petcareweb.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepo extends JpaRepository<Client, Integer> {
}
