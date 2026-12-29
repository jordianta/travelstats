package com.trebol.travelstats.controllers.rest;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.FlightDTO;
import com.trebol.travelstats.services.AdminFlightService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/admin/flights")
public class AdminFlightController {

    private final AdminFlightService adminFlightService;

    @GetMapping
    public List<AdminFlightDTO> getAllFlights() {
        return adminFlightService.getAllFlights();
    }

    @PutMapping("/{flightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateFlight(@PathVariable final Long flightId, @RequestBody final FlightDTO flightDTO) {
        adminFlightService.updateFlight(flightId, flightDTO);
    }

    @DeleteMapping("/{flightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlight(@PathVariable final Long flightId) {
        adminFlightService.deleteFlight(flightId);
    }
}
