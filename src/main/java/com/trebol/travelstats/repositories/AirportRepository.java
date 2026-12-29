package com.trebol.travelstats.repositories;

import com.trebol.travelstats.domainobjects.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    List<Airport> findByDeletedFalse();

    List<Airport> findByDeletedTrue();

    boolean existsByIdAndDeletedTrue(Long id);

    boolean existsByIataCodeIgnoreCaseAndDeletedFalse(String iataCode);

}
