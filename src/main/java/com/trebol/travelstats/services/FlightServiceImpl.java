package com.trebol.travelstats.services;

import com.trebol.travelstats.datatransferobjects.FlightDTO;
import com.trebol.travelstats.mappers.FlightMapper;
import com.trebol.travelstats.repositories.AirportRepository;
import com.trebol.travelstats.repositories.FlightRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@AllArgsConstructor
@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;
    private final CurrentUserProvider currentUserProvider;
    private final AirportRepository airportRepository;

    @Override
    public List<FlightDTO> getAllFlights() {
        return flightRepository.findByUserOrderByDateAsc(currentUserProvider.getCurrentUser())
                               .stream()
                               .map(flightMapper::map)
                               .toList();
    }

    @Override
    public void createFlight(final FlightDTO flightDTO) {
        final var flight = flightMapper.map(flightDTO);
        if (airportRepository.existsByIdAndDeletedTrue(flight.getOrigin().getId())
                || airportRepository.existsByIdAndDeletedTrue(flight.getDestination().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The airport has been deleted");
        }
        flight.setUser(currentUserProvider.getCurrentUser());
        flightRepository.save(flight);
    }

    @Override
    public void deleteFlight(final Long flightId) {
        flightRepository.deleteByIdAndUser(flightId, currentUserProvider.getCurrentUser());
    }
}
