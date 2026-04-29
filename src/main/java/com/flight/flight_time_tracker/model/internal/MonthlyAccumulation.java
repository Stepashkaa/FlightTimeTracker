package com.flight.flight_time_tracker.model.internal;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class MonthlyAccumulation {

    private Duration totalDuration = Duration.ZERO;
    private Map<LocalDate, Duration> dayDurations = new HashMap<>();
    private Map<Integer, Duration> weekDurations = new HashMap<>();

    public MonthlyAccumulation() {
    }

    public Duration getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(Duration totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Map<LocalDate, Duration> getDayDurations() {
        return dayDurations;
    }

    public void setDayDurations(Map<LocalDate, Duration> dayDurations) {
        this.dayDurations = dayDurations;
    }

    public Map<Integer, Duration> getWeekDurations() {
        return weekDurations;
    }

    public void setWeekDurations(Map<Integer, Duration> weekDurations) {
        this.weekDurations = weekDurations;
    }
}