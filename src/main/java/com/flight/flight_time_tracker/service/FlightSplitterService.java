package com.flight.flight_time_tracker.service;

import com.flight.flight_time_tracker.model.internal.FlightSegment;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FlightSplitterService {

    public List<FlightSegment> splitByDay(LocalDateTime departureTime, LocalDateTime arrivalTime) {
        validateTimes(departureTime, arrivalTime);

        List<FlightSegment> segments = new ArrayList<>();
        LocalDateTime currentStart = departureTime;

        while (currentStart.toLocalDate().isBefore(arrivalTime.toLocalDate())) {
            LocalDate currentDate = currentStart.toLocalDate();
            LocalDateTime endOfDay = currentDate.plusDays(1).atStartOfDay();

            Duration duration = Duration.between(currentStart, endOfDay);
            segments.add(new FlightSegment(currentDate, duration));

            currentStart = endOfDay;
        }

        Duration lastSegmentDuration = Duration.between(currentStart, arrivalTime);
        segments.add(new FlightSegment(currentStart.toLocalDate(), lastSegmentDuration));

        return segments;
    }

    private void validateTimes(LocalDateTime departureTime, LocalDateTime arrivalTime) {
        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException("Время отправления и время прибытия не должны быть null");
        }

        if (!arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException("Время прибытия должно быть позже времени отправления");
        }
    }
}