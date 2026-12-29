package com.trebol.travelstats.repositories;

import com.trebol.travelstats.domainobjects.Flight;
import com.trebol.travelstats.domainobjects.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByUserOrderByDateAsc(User user);

    List<Flight> findByUser(User user);

    @EntityGraph(attributePaths = "user", type = EntityGraph.EntityGraphType.LOAD)
    List<Flight> findAllByOrderByDateDesc();

    // Flights of all users that use an airport
    @EntityGraph(attributePaths = "user", type = EntityGraph.EntityGraphType.LOAD)
    List<Flight> findByOriginIdOrDestinationIdOrderByDateDesc(Long originId, Long destinationId);

    @Transactional
    void deleteByIdAndUser(Long id, User user);

}
