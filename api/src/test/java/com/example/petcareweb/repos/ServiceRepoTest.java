package com.example.petcareweb.repos;

import com.example.petcareweb.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the search query from ServiceRepo against an in-memory H2 database in MySQL mode.
 */
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:petcare;MODE=MySQL;NON_KEYWORDS=USER,VALUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ServiceRepoTest {

    @Autowired
    private ServiceRepo serviceRepo;
    @Autowired
    private UserRepo userRepo;

    @BeforeEach
    void setUp() {
        Company vilnius = company("laimingos", "Vilnius");
        Company kaunas = company("pukuotas", "Kaunas");

        service("Vet check", ServiceType.VETERINARY, 35, vilnius, List.of(PetSpecies.DOG, PetSpecies.CAT), true, false);
        service("Grooming", ServiceType.GROOMING, 45, vilnius, List.of(PetSpecies.DOG), true, true);
        service("Dog walk", ServiceType.WALKING, 12, kaunas, List.of(PetSpecies.DOG), true, false);
        service("Old offer", ServiceType.WALKING, 5, kaunas, List.of(PetSpecies.DOG), false, false);
    }

    private Company company(String username, String city) {
        Company company = new Company();
        company.setUsername(username);
        company.setCity(city);
        return userRepo.save(company);
    }

    private void service(String title, ServiceType type, double price, Company company,
                         List<PetSpecies> species, boolean active, boolean temporarilyUnavailable) {
        Service service = new Service();
        service.setTitle(title);
        service.setServiceType(type);
        service.setPrice(price);
        service.setDurationMinutes(60);
        service.setServiceLocation(ServiceLocation.AT_PROVIDER);
        service.setMaxPetSize(PetSize.LARGE);
        service.setCompany(company);
        service.getAllowedSpecies().addAll(species);
        service.setActive(active);
        service.setTemporarilyUnavailable(temporarilyUnavailable);
        serviceRepo.save(service);
    }

    private List<String> titles(List<Service> services) {
        return services.stream().map(Service::getTitle).toList();
    }

    @Test
    void inactiveServicesAreNeverReturned() {
        assertThat(titles(serviceRepo.search(null, null, null, null, null, null, null, false)))
                .containsExactlyInAnyOrder("Vet check", "Grooming", "Dog walk");
    }

    @Test
    void filtersByCityOfTheCompany() {
        assertThat(titles(serviceRepo.search(null, null, null, "Kaunas", null, null, null, false)))
                .containsExactly("Dog walk");
    }

    @Test
    void filtersBySpeciesTheServiceAccepts() {
        assertThat(titles(serviceRepo.search(null, null, null, null, PetSpecies.CAT, null, null, false)))
                .containsExactly("Vet check");
    }

    @Test
    void filtersByPriceRangeAndType() {
        assertThat(titles(serviceRepo.search(null, 10.0, 40.0, null, null, null, null, false)))
                .containsExactlyInAnyOrder("Vet check", "Dog walk");
        assertThat(titles(serviceRepo.search(ServiceType.GROOMING, null, null, null, null, null, null, false)))
                .containsExactly("Grooming");
    }

    @Test
    void onlyAvailableHidesTemporarilyUnavailableServices() {
        assertThat(titles(serviceRepo.search(null, null, null, "Vilnius", null, null, null, true)))
                .containsExactly("Vet check");
    }
}
