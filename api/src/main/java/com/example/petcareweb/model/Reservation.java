package com.example.petcareweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    private Client client;
    @ManyToOne
    private Pet pet;
    @ManyToOne
    private Service service;
    @ManyToOne
    private Employee caregiver;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.CREATED;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private String performedActions;
    private Double distanceKm;
    private boolean fed;
    @JsonIgnore
    @ElementCollection
    @Column(columnDefinition = "LONGTEXT")
    private List<String> photos = new ArrayList<>();
    @JsonIgnore
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Incident> incidents = new ArrayList<>();
    @JsonIgnore
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Message> messages = new ArrayList<>();

    @Override
    public String toString() {
        return service.getTitle() + " " + startTime + " [" + status + "]";
    }
}
