package com.example.petcareweb.controllers;

import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.*;
import com.example.petcareweb.utils.CalendarHelper;
import com.example.petcareweb.utils.CalendarUtils;
import com.example.petcareweb.utils.TokenStore;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@RestController
public class ReservationController {
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private ServiceRepo serviceRepo;
    @Autowired
    private PetRepo petRepo;
    @Autowired
    private EmployeeRepo employeeRepo;
    @Autowired
    private IncidentRepo incidentRepo;
    @Autowired
    private TokenStore tokenStore;
    @Autowired
    private CalendarHelper calendarHelper;

    public static boolean isParticipant(User user, Reservation reservation) {
        return user != null && (reservation.getClient().getId() == user.getId()
                || reservation.getCaregiver().getId() == user.getId()
                || reservation.getService().getCompany().getId() == user.getId());
    }

    @PostMapping(value = "/api/reservations")
    @ResponseBody
    public Reservation createReservation(@RequestHeader("Authorization") String token, @RequestBody String info) {
        User user = tokenStore.getUser(token);
        if (!(user instanceof Client) || user.isBlocked()) return null;
        Client client = (Client) user;
        Properties properties = new Gson().fromJson(info, Properties.class);
        Service service = serviceRepo.findById(Integer.parseInt(properties.getProperty("serviceId"))).orElse(null);
        Pet pet = petRepo.findById(Integer.parseInt(properties.getProperty("petId"))).orElse(null);
        Employee caregiver = employeeRepo.findById(Integer.parseInt(properties.getProperty("caregiverId"))).orElse(null);
        LocalDateTime start = LocalDateTime.parse(properties.getProperty("startTime"));

        if (service == null || pet == null || caregiver == null) return null;
        if (pet.getOwner().getId() != client.getId()) return null;
        if (!service.isActive() || service.isTemporarilyUnavailable()) return null;
        if (!service.getAllowedSpecies().contains(pet.getSpecies())
                || pet.getSize().ordinal() > service.getMaxPetSize().ordinal()) return null;
        if (!calendarHelper.isFree(service, caregiver.getId(), start)) return null;
        LocalDateTime end = start.plusMinutes(service.getDurationMinutes());
        for (Reservation other : reservationRepo.findByPet_IdAndStatusNot(pet.getId(), ReservationStatus.CANCELLED)) {
            if (CalendarUtils.overlaps(start, end, other.getStartTime(), other.getEndTime())) return null;
        }

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setPet(pet);
        reservation.setService(service);
        reservation.setCaregiver(caregiver);
        reservation.setStartTime(start);
        reservation.setEndTime(end);
        reservation.setStatus(ReservationStatus.CREATED);
        return reservationRepo.save(reservation);
    }

    @GetMapping(value = "/api/reservations/my")
    @ResponseBody
    public List<Reservation> getMyReservations(@RequestHeader("Authorization") String token) {
        User user = tokenStore.getUser(token);
        if (user instanceof Client) return reservationRepo.findByClient_Id(user.getId());
        if (user instanceof Employee) return reservationRepo.findByCaregiver_Id(user.getId());
        return new ArrayList<>();
    }

    @GetMapping(value = "/api/reservations/{id}")
    @ResponseBody
    public Reservation getReservation(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Reservation reservation = reservationRepo.findById(id).orElse(null);
        if (reservation == null || !isParticipant(user, reservation)) return null;
        return reservation;
    }

    @PutMapping(value = "/api/reservations/{id}/cancel")
    @ResponseBody
    public Reservation cancel(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Reservation reservation = reservationRepo.findById(id).orElse(null);
        if (user == null || reservation == null || reservation.getClient().getId() != user.getId()) return null;
        if (reservation.getStatus() != ReservationStatus.CREATED && reservation.getStatus() != ReservationStatus.CONFIRMED) return null;
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepo.save(reservation);
    }

    private Reservation getCaregiverReservation(String token, int id) {
        User user = tokenStore.getUser(token);
        Reservation reservation = reservationRepo.findById(id).orElse(null);
        if (user == null || reservation == null || reservation.getCaregiver().getId() != user.getId()) return null;
        return reservation;
    }

    private Reservation getReservationInProgress(String token, int id) {
        Reservation reservation = getCaregiverReservation(token, id);
        if (reservation == null || reservation.getStatus() != ReservationStatus.IN_PROGRESS) return null;
        return reservation;
    }

    @PutMapping(value = "/api/reservations/{id}/confirm")
    @ResponseBody
    public Reservation confirm(@RequestHeader("Authorization") String token, @PathVariable int id) {
        Reservation reservation = getCaregiverReservation(token, id);
        if (reservation == null || reservation.getStatus() != ReservationStatus.CREATED) return null;
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepo.save(reservation);
    }

    @PutMapping(value = "/api/reservations/{id}/start")
    @ResponseBody
    public Reservation start(@RequestHeader("Authorization") String token, @PathVariable int id) {
        Reservation reservation = getCaregiverReservation(token, id);
        if (reservation == null || reservation.getStatus() != ReservationStatus.CONFIRMED) return null;
        reservation.setActualStart(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.IN_PROGRESS);
        return reservationRepo.save(reservation);
    }

    @PutMapping(value = "/api/reservations/{id}/finish")
    @ResponseBody
    public Reservation finish(@RequestHeader("Authorization") String token, @PathVariable int id) {
        Reservation reservation = getCaregiverReservation(token, id);
        if (reservation == null || reservation.getStatus() != ReservationStatus.IN_PROGRESS) return null;
        reservation.setActualEnd(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.COMPLETED);
        return reservationRepo.save(reservation);
    }

    @PutMapping(value = "/api/reservations/{id}/work")
    @ResponseBody
    public Reservation saveWork(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody String info) {
        Reservation reservation = getReservationInProgress(token, id);
        if (reservation == null) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        reservation.setPerformedActions(properties.getProperty("performedActions"));
        reservation.setFed(Boolean.parseBoolean(properties.getProperty("fed")));
        if (reservation.getService().getServiceType() == ServiceType.WALKING && properties.getProperty("distanceKm") != null) {
            reservation.setDistanceKm(Double.parseDouble(properties.getProperty("distanceKm")));
        }
        return reservationRepo.save(reservation);
    }

    @PostMapping(value = "/api/reservations/{id}/photos")
    @ResponseBody
    public Reservation addPhoto(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody String info) {
        Reservation reservation = getReservationInProgress(token, id);
        if (reservation == null) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        reservation.getPhotos().add(properties.getProperty("image"));
        return reservationRepo.save(reservation);
    }

    @GetMapping(value = "/api/reservations/{id}/incidents")
    @ResponseBody
    public List<Incident> getIncidents(@RequestHeader("Authorization") String token, @PathVariable int id) {
        User user = tokenStore.getUser(token);
        Reservation reservation = reservationRepo.findById(id).orElse(null);
        if (reservation == null || !isParticipant(user, reservation)) return new ArrayList<>();
        return incidentRepo.findByReservation_Id(id);
    }

    @PostMapping(value = "/api/reservations/{id}/incidents")
    @ResponseBody
    public Incident addIncident(@RequestHeader("Authorization") String token, @PathVariable int id, @RequestBody String info) {
        Reservation reservation = getReservationInProgress(token, id);
        if (reservation == null) return null;
        Properties properties = new Gson().fromJson(info, Properties.class);
        Incident incident = new Incident();
        incident.setReservation(reservation);
        incident.setIncidentMessage(properties.getProperty("incidentMessage"));
        incident.setRegDate(LocalDateTime.now());
        return incidentRepo.save(incident);
    }
}
