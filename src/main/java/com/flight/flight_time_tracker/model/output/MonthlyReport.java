package com.flight.flight_time_tracker.model.output;

public class MonthlyReport {

    private String month;
    private double flightTimeHours;
    private boolean monthlyLimitExceeded;
    private boolean weeklyLimitExceeded;
    private boolean dailyLimitExceeded;

    public MonthlyReport() {
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getFlightTimeHours() {
        return flightTimeHours;
    }

    public void setFlightTimeHours(double flightTimeHours) {
        this.flightTimeHours = flightTimeHours;
    }

    public boolean isMonthlyLimitExceeded() {
        return monthlyLimitExceeded;
    }

    public void setMonthlyLimitExceeded(boolean monthlyLimitExceeded) {
        this.monthlyLimitExceeded = monthlyLimitExceeded;
    }

    public boolean isWeeklyLimitExceeded() {
        return weeklyLimitExceeded;
    }

    public void setWeeklyLimitExceeded(boolean weeklyLimitExceeded) {
        this.weeklyLimitExceeded = weeklyLimitExceeded;
    }

    public boolean isDailyLimitExceeded() {
        return dailyLimitExceeded;
    }

    public void setDailyLimitExceeded(boolean dailyLimitExceeded) {
        this.dailyLimitExceeded = dailyLimitExceeded;
    }
}
