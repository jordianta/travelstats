package com.trebol.travelstats.services;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.AirportDTO;
import com.trebol.travelstats.domainobjects.Airport;
import com.trebol.travelstats.mappers.AirportMapper;
import com.trebol.travelstats.mappers.FlightMapper;
import com.trebol.travelstats.repositories.AirportRepository;
import com.trebol.travelstats.repositories.CountryRepository;
import com.trebol.travelstats.repositories.FlightRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@AllArgsConstructor
@Service
public class AdminAirportServiceImpl implements AdminAirportService {

    private final AirportRepository airportRepository;
    private final CountryRepository countryRepository;
    private final FlightRepository flightRepository;
    private final AirportMapper airportMapper;
    private final FlightMapper flightMapper;

    @Override
    public List<AirportDTO> getDeletedAirports() {
        return airportRepository.findByDeletedTrue()
                                .stream()
                                .map(airportMapper::map)
                                .toList();
    }

    @Override
    public List<AdminFlightDTO> getFlightsOfAirport(final Long airportId) {
        return flightRepository.findByOriginIdOrDestinationIdOrderByDateDesc(airportId, airportId)
                               .stream()
                               .map(flight -> new AdminFlightDTO(flight.getUser().getUserName(), flightMapper.map(flight)))
                               .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public void restoreAirport(final Long airportId) {
        final var airport = airportRepository.findById(airportId)
                                             .filter(Airport::isDeleted)
                                             .orElseThrow(() -> new EntityNotFoundException("Deleted airport not found: " + airportId));
        // Another airport may have taken the code in the meantime
        checkIataCodeIsFree(airport.getIataCode());
        airport.setDeleted(false);
        airportRepository.save(airport);
    }

    @Override
    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public void createAirport(final AirportDTO airportDTO) {
        final var airport = toAirport(airportDTO);
        checkIataCodeIsFree(airport.getIataCode());
        airport.setId(null);
        airportRepository.save(airport);
    }

    @Override
    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public void updateAirport(final Long airportId, final AirportDTO airportDTO) {
        final var existing = findAirport(airportId);
        final var airport = toAirport(airportDTO);
        if (!airport.getIataCode().equalsIgnoreCase(existing.getIataCode())) {
            checkIataCodeIsFree(airport.getIataCode());
        }
        airport.setId(existing.getId());
        airportRepository.save(airport);
    }

    @Override
    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public void deleteAirport(final Long airportId) {
        final var airport = findAirport(airportId);
        // Always a soft delete, so it can be restored
        airport.setDeleted(true);
        airportRepository.save(airport);
    }

    // A deleted airport cannot be edited or deleted again
    private Airport findAirport(final Long airportId) {
        return airportRepository.findById(airportId)
                                .filter(airport -> !airport.isDeleted())
                                .orElseThrow(() -> new EntityNotFoundException("Airport not found: " + airportId));
    }

    private Airport toAirport(final AirportDTO dto) {
        if (isInvalidText(dto.name()) || isInvalidText(dto.city())) {
            throw badRequest("Name and city are required, up to 100 characters");
        }
        if (dto.iataCode() == null || !dto.iataCode().matches("[A-Za-z]{3}")) {
            throw badRequest("The IATA code must have 3 letters");
        }
        if (isOutOfRange(dto.latitude(), 90) || isOutOfRange(dto.longitude(), 180)) {
            throw badRequest("Latitude or longitude is not valid");
        }
        if (dto.country() == null || dto.country().id() == null) {
            throw badRequest("The country is required");
        }

        final var airport = airportMapper.map(dto);
        airport.setIataCode(dto.iataCode().toUpperCase());
        airport.setCountry(countryRepository.findById(dto.country().id())
                                            .orElseThrow(() -> badRequest("Unknown country")));
        return airport;
    }

    private void checkIataCodeIsFree(final String iataCode) {
        if (airportRepository.existsByIataCodeIgnoreCaseAndDeletedFalse(iataCode)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There is already an airport with code " + iataCode);
        }
    }

    private static boolean isInvalidText(final String text) {
        return text == null || text.isBlank() || text.length() > 100;
    }

    private static boolean isOutOfRange(final Float value, final int limit) {
        return value == null || Math.abs(value) > limit;
    }

    private static ResponseStatusException badRequest(final String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
