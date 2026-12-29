package com.trebol.travelstats.services;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.AirportDTO;

import java.util.List;

// Management of airports. Access is restricted to admins in WebSecurityConfig
public interface AdminAirportService {

    List<AirportDTO> getDeletedAirports();

    List<AdminFlightDTO> getFlightsOfAirport(Long airportId);

    void restoreAirport(Long airportId);

    void createAirport(AirportDTO airportDTO);

    void updateAirport(Long airportId, AirportDTO airportDTO);

    void deleteAirport(Long airportId);
}
