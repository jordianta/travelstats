package com.trebol.travelstats.controllers.rest;

import com.trebol.travelstats.datatransferobjects.AdminFlightDTO;
import com.trebol.travelstats.datatransferobjects.AirportDTO;
import com.trebol.travelstats.services.AdminAirportService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("api/admin/airports")
public class AdminAirportController {

    private final AdminAirportService adminAirportService;

    @GetMapping("/deleted")
    public List<AirportDTO> getDeletedAirports() {
        return adminAirportService.getDeletedAirports();
    }

    @GetMapping("/{airportId}/flights")
    public List<AdminFlightDTO> getFlightsOfAirport(@PathVariable final Long airportId) {
        return adminAirportService.getFlightsOfAirport(airportId);
    }

    @PostMapping("/{airportId}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restoreAirport(@PathVariable final Long airportId) {
        adminAirportService.restoreAirport(airportId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createAirport(@RequestBody final AirportDTO airportDTO) {
        adminAirportService.createAirport(airportDTO);
    }

    @PutMapping("/{airportId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAirport(@PathVariable final Long airportId, @RequestBody final AirportDTO airportDTO) {
        adminAirportService.updateAirport(airportId, airportDTO);
    }

    @DeleteMapping("/{airportId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAirport(@PathVariable final Long airportId) {
        adminAirportService.deleteAirport(airportId);
    }
}
