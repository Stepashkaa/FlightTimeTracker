package com.flight.flight_time_tracker.model.internal;

import com.flight.flight_time_tracker.model.input.Specialist;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class SpecialistWorkLog {

    private Specialist specialist;
    private Map<YearMonth, MonthlyAccumulation> monthlyData = new HashMap<>();

    public SpecialistWorkLog() {
    }

    public SpecialistWorkLog(Specialist specialist) {
        this.specialist = specialist;
    }

    public Specialist getSpecialist() {
        return specialist;
    }

    public void setSpecialist(Specialist specialist) {
        this.specialist = specialist;
    }

    public Map<YearMonth, MonthlyAccumulation> getMonthlyData() {
        return monthlyData;
    }

    public void setMonthlyData(Map<YearMonth, MonthlyAccumulation> monthlyData) {
        this.monthlyData = monthlyData;
    }
}