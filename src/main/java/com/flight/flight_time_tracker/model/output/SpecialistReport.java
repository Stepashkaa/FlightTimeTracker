package com.flight.flight_time_tracker.model.output;

import java.util.List;

public class SpecialistReport {

    private long id;
    private String fullName;
    private String position;
    private List<MonthlyReport> months;

    public SpecialistReport() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public List<MonthlyReport> getMonths() {
        return months;
    }

    public void setMonths(List<MonthlyReport> months) {
        this.months = months;
    }
}