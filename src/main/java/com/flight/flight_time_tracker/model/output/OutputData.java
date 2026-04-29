package com.flight.flight_time_tracker.model.output;

import java.util.List;

public class OutputData {

    private List<SpecialistReport> specialists;

    public OutputData() {
    }

    public List<SpecialistReport> getSpecialists() {
        return specialists;
    }

    public void setSpecialists(List<SpecialistReport> specialists) {
        this.specialists = specialists;
    }
}