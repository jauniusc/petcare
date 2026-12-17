package com.example.petcareweb.controllers;

import com.example.petcareweb.model.*;
import com.example.petcareweb.repos.ReservationRepo;
import com.example.petcareweb.repos.ServiceRepo;
import com.example.petcareweb.utils.CalendarHelper;
import com.example.petcareweb.utils.FreeSlot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
public class ServiceController {
    @Autowired
    private ServiceRepo serviceRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private UserController userController;
    @Autowired
    private CalendarHelper calendarHelper;

    @GetMapping(value = "/api/services/search")
    @ResponseBody
    public List<Service> search(@RequestParam(required = false) ServiceType type,
                                @RequestParam(required = false) Double minPrice,
                                @RequestParam(required = false) Double maxPrice,
                                @RequestParam(required = false) String city,
                                @RequestParam(required = false) String dateTime,
                                @RequestParam(required = false) PetSpecies species,
                                @RequestParam(required = false) PetSize size,
                                @RequestParam(required = false) Integer maxDuration,
                                @RequestParam(required = false) Double minRating,
                                @RequestParam(required = false) ServiceLocation location,
                                @RequestParam(defaultValue = "false") boolean onlyAvailable,
                                @RequestParam(defaultValue = "price") String sort) {
        List<Service> services = serviceRepo.search(type, minPrice, maxPrice, city, species, maxDuration, location, onlyAvailable);
        List<Service> result = new ArrayList<>();
        for (Service service : services) {
            if (size != null && size.ordinal() > service.getMaxPetSize().ordinal()) continue;
            if (minRating != null && userController.getRating(service.getCompany().getId()) < minRating) continue;
            if (dateTime != null && !hasFreeSlotAt(service, LocalDateTime.parse(dateTime))) continue;
            result.add(service);
        }
        if (sort.equals("rating")) {
            result.sort((a, b) -> Double.compare(userController.getRating(b.getCompany().getId()),
                    userController.getRating(a.getCompany().getId())));
        } else if (sort.equals("popularity")) {
            result.sort((a, b) -> Long.compare(reservationRepo.countByService_Id(b.getId()),
                    reservationRepo.countByService_Id(a.getId())));
        } else {
            result.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        }
        return result;
    }

    private boolean hasFreeSlotAt(Service service, LocalDateTime dateTime) {
        for (FreeSlot slot : calendarHelper.getFreeSlots(service, dateTime.toLocalDate())) {
            if (!dateTime.isBefore(slot.getStart()) && dateTime.isBefore(slot.getEnd())) return true;
        }
        return false;
    }

    @GetMapping(value = "/api/services/{id}")
    @ResponseBody
    public Service getService(@PathVariable int id) {
        return serviceRepo.findById(id).orElse(null);
    }

    @GetMapping(value = "/api/services/{id}/free-slots")
    @ResponseBody
    public List<FreeSlot> getFreeSlots(@PathVariable int id, @RequestParam String date) {
        Service service = serviceRepo.findById(id).orElse(null);
        if (service == null) return new ArrayList<>();
        return calendarHelper.getFreeSlots(service, LocalDate.parse(date));
    }
}
