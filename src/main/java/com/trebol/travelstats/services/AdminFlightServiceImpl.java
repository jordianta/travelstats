package com.trebol.travelstats.services;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.FlightDTO;
import com.trebol.travelstats.domainobjects.Airport;
import com.trebol.travelstats.domainobjects.Flight;
import com.trebol.travelstats.mappers.FlightMapper;
import com.trebol.travelstats.repositories.AirportRepository;
import com.trebol.travelstats.repositories.FlightRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@AllArgsConstructor
@Service
public class AdminFlightServiceImpl implements AdminFlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;
    private final AirportRepository airportRepository;

    @Override
    public List<AdminFlightDTO> getAllFlights() {
        return flightRepository.findAllByOrderByDateDesc()
                               .stream()
                               .map(flight -> new AdminFlightDTO(flight.getUser().getUserName(), flightMapper.map(flight)))
                               .toList();
    }

    @Override
    @Transactional
    public void updateFlight(final Long flightId, final FlightDTO flightDTO) {
        final var existing = findFlight(flightId);
        final var flight = flightMapper.map(flightDTO);
        checkAirport(flight.getOrigin(), existing);
        checkAirport(flight.getDestination(), existing);
        // Editing a flight never changes its owner
        flight.setId(existing.getId());
        flight.setUser(existing.getUser());
        flightRepository.save(flight);
    }

    @Override
    @Transactional
    public void deleteFlight(final Long flightId) {
        flightRepository.delete(findFlight(flightId));
    }

    // A deleted airport is only accepted if the flight already had it
    private void checkAirport(final Airport airport, final Flight existing) {
        final var id = airport.getId();
        if (!id.equals(existing.getOrigin().getId()) && !id.equals(existing.getDestination().getId())
                && airportRepository.existsByIdAndDeletedTrue(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The airport has been deleted");
        }
    }

    private Flight findFlight(final Long flightId) {
        return flightRepository.findById(flightId)
                               .orElseThrow(() -> new EntityNotFoundException("Flight not found: " + flightId));
    }
}
