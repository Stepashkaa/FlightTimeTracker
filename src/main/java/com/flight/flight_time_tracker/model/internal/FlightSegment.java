package com.flight.flight_time_tracker.model.internal;

import java.time.Duration;
import java.time.LocalDate;

public class FlightSegment {

    private LocalDate date;
    private Duration duration;

    public FlightSegment() {
    }

    public FlightSegment(LocalDate date, Duration duration) {
        this.date = date;
        this.duration = duration;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }
}
