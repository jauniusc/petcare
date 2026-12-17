package com.example.petcareweb.repos;

import com.example.petcareweb.model.PetSpecies;
import com.example.petcareweb.model.Service;
import com.example.petcareweb.model.ServiceLocation;
import com.example.petcareweb.model.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServiceRepo extends JpaRepository<Service, Integer> {
    @Query("""
            SELECT s FROM Service s
            WHERE s.active = true
              AND (:type IS NULL OR s.serviceType = :type)
              AND (:minPrice IS NULL OR s.price >= :minPrice)
              AND (:maxPrice IS NULL OR s.price <= :maxPrice)
              AND (:city IS NULL OR s.company.city = :city)
              AND (:species IS NULL OR :species MEMBER OF s.allowedSpecies)
              AND (:maxDuration IS NULL OR s.durationMinutes <= :maxDuration)
              AND (:location IS NULL OR s.serviceLocation = :location)
              AND (:onlyAvailable = false OR s.temporarilyUnavailable = false)
            """)
    List<Service> search(@Param("type") ServiceType type,
                         @Param("minPrice") Double minPrice,
                         @Param("maxPrice") Double maxPrice,
                         @Param("city") String city,
                         @Param("species") PetSpecies species,
                         @Param("maxDuration") Integer maxDuration,
                         @Param("location") ServiceLocation location,
                         @Param("onlyAvailable") boolean onlyAvailable);
}
