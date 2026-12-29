package com.trebol.travelstats.services;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.FlightDTO;

import java.util.List;

public interface AdminFlightService {

    List<AdminFlightDTO> getAllFlights();

    void updateFlight(Long flightId, FlightDTO flightDTO);

    void deleteFlight(Long flightId);
}
