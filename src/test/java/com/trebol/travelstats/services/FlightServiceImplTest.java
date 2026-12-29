package com.trebol.travelstats.services;

import com.trebol.travelstats.domainobjects.User;
import com.trebol.travelstats.datatransferobjects.FlightDTO;
import com.trebol.travelstats.domainobjects.Flight;
import com.trebol.travelstats.mappers.AirportMapperImpl;
import com.trebol.travelstats.mappers.CarrierMapperImpl;
import com.trebol.travelstats.mappers.CountryMapperImpl;
import com.trebol.travelstats.mappers.FlightMapper;
import com.trebol.travelstats.mappers.FlightMapperImpl;
import com.trebol.travelstats.repositories.AirportRepository;
import com.trebol.travelstats.repositories.FlightRepository;
import com.trebol.travelstats.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {FlightMapperImpl.class, AirportMapperImpl.class, CarrierMapperImpl.class, CountryMapperImpl.class})
class FlightServiceImplTest {

    private static final List<Flight> FLIGHTS_FROM_DB = TestUtils.createFlightList();
    private static final List<FlightDTO> FLIGHTS_EXPECTED = TestUtils.createFlightDTOList();

    private final ArgumentCaptor<Flight> createArgumentCaptor = ArgumentCaptor.forClass(Flight.class);

    @Mock
    private FlightRepository flightRepository;

    @Autowired
    private FlightMapper flightMapper;

    private FlightService flightService;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private AirportRepository airportRepository;

    private final User user = new User();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        flightService = new FlightServiceImpl(flightRepository, flightMapper, currentUserProvider, airportRepository);
    }

    @Test
    void getAllFlights() {
        // given
        when(flightRepository.findByUserOrderByDateAsc(user)).thenReturn(FLIGHTS_FROM_DB);

        // when
        final var allFlights = flightService.getAllFlights();

        // then
        assertThat(allFlights, is(FLIGHTS_EXPECTED));
    }

    @Test
    void getAllFlights_WithEmptyList() {
        // given
        when(flightRepository.findByUserOrderByDateAsc(user)).thenReturn(Collections.emptyList());

        // when
        final var allFlights = flightService.getAllFlights();

        // then
        assertThat(allFlights, hasSize(0));
    }

    @Test
    void createFlight() {
        // given
        final var flightDTO = TestUtils.createBCNToJFKFlightDTO();

        // when
        flightService.createFlight(flightDTO);

        // then
        verify(flightRepository, times(1)).save(createArgumentCaptor.capture());
        final var flightStored = createArgumentCaptor.getValue();
        assertEquals(user, flightStored.getUser());
        assertEquals(flightDTO.number(), flightStored.getNumber());
        assertEquals(flightDTO.distance(), flightStored.getDistance());
        assertEquals(flightDTO.carrier().iataCode(), flightStored.getCarrier().getIataCode());
        assertEquals(flightDTO.origin().iataCode(), flightStored.getOrigin().getIataCode());
        assertEquals(flightDTO.destination().iataCode(), flightStored.getDestination().getIataCode());
    }

    @Test
    void deleteFlight() {
        // given
        final Long flightId = 1L;

        // when
        flightService.deleteFlight(flightId);

        // then
        verify(flightRepository).deleteByIdAndUser(flightId, user);
    }

}