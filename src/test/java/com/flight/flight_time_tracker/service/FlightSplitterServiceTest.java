package com.flight.flight_time_tracker.service;

import com.flight.flight_time_tracker.model.internal.FlightSegment;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightSplitterServiceTest {

    private final FlightSplitterService flightSplitterService = new FlightSplitterService();

    @Test
    void splitByDay_shouldReturnOneSegment_whenFlightInOneDay() {
        LocalDateTime departure = LocalDateTime.of(2021, 1, 5, 8, 0);
        LocalDateTime arrival = LocalDateTime.of(2021, 1, 5, 12, 30);

        List<FlightSegment> segments = flightSplitterService.splitByDay(departure, arrival);

        assertEquals(1, segments.size());
        assertEquals(LocalDate.of(2021, 1, 5), segments.get(0).getDate());
        assertEquals(Duration.ofHours(4).plusMinutes(30), segments.get(0).getDuration());
    }

    @Test
    void splitByDay_shouldSplitFlight_whenFlightCrossesMidnight() {
        LocalDateTime departure = LocalDateTime.of(2021, 1, 31, 23, 0);
        LocalDateTime arrival = LocalDateTime.of(2021, 2, 1, 2, 0);

        List<FlightSegment> segments = flightSplitterService.splitByDay(departure, arrival);

        assertEquals(2, segments.size());

        assertEquals(LocalDate.of(2021, 1, 31), segments.get(0).getDate());
        assertEquals(Duration.ofHours(1), segments.get(0).getDuration());

        assertEquals(LocalDate.of(2021, 2, 1), segments.get(1).getDate());
        assertEquals(Duration.ofHours(2), segments.get(1).getDuration());
    }

    @Test
    void splitByDay_shouldThrowException_whenArrivalBeforeDeparture() {
        LocalDateTime departure = LocalDateTime.of(2021, 1, 5, 12, 0);
        LocalDateTime arrival = LocalDateTime.of(2021, 1, 5, 8, 0);

        assertThrows(IllegalArgumentException.class,
                () -> flightSplitterService.splitByDay(departure, arrival));
    }

    @Test
    void splitByDay_shouldThrowException_whenDepartureIsNull() {
        LocalDateTime arrival = LocalDateTime.of(2021, 1, 5, 8, 0);

        assertThrows(IllegalArgumentException.class,
                () -> flightSplitterService.splitByDay(null, arrival));
    }
}