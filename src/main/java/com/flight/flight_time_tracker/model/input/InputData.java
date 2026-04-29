package com.flight.flight_time_tracker.model.input;

import java.util.List;

public class InputData {

    private List<Specialist> specialists;
    private List<Flight> flights;

    public InputData() {
    }

    public List<Specialist> getSpecialists() {
        return specialists;
    }

    public void setSpecialists(List<Specialist> specialists) {
        this.specialists = specialists;
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public void setFlights(List<Flight> flights) {
        this.flights = flights;
    }
}