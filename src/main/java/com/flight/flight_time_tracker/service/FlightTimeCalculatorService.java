package com.flight.flight_time_tracker.service;

import com.flight.flight_time_tracker.model.input.Flight;
import com.flight.flight_time_tracker.model.input.InputData;
import com.flight.flight_time_tracker.model.input.Specialist;
import com.flight.flight_time_tracker.model.internal.FlightSegment;
import com.flight.flight_time_tracker.model.internal.MonthlyAccumulation;
import com.flight.flight_time_tracker.model.internal.SpecialistWorkLog;
import com.flight.flight_time_tracker.model.output.MonthlyReport;
import com.flight.flight_time_tracker.model.output.OutputData;
import com.flight.flight_time_tracker.model.output.SpecialistReport;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

public class FlightTimeCalculatorService {

    private static final long MONTH_LIMIT_HOURS = 80;
    private static final long WEEK_LIMIT_HOURS = 36;
    private static final long DAY_LIMIT_HOURS = 8;

    private final FlightSplitterService flightSplitterService = new FlightSplitterService();

    public OutputData calculate(InputData inputData) {
        validateInputData(inputData);

        Map<Long, Specialist> specialistsById = inputData.getSpecialists().stream()
                .collect(Collectors.toMap(Specialist::getId, specialist -> specialist));

        Set<YearMonth> allMonths = extractAllMonths(inputData.getFlights());

        Map<Long, SpecialistWorkLog> workLogs = initializeWorkLogs(inputData.getSpecialists(), allMonths);

        for (Flight flight : inputData.getFlights()) {
            processFlight(flight, specialistsById, workLogs);
        }

        return buildOutputData(workLogs, allMonths);
    }

    private void validateInputData(InputData inputData) {
        if (inputData == null) {
            throw new IllegalArgumentException("Входные данные не должны быть null");
        }
        if (inputData.getSpecialists() == null) {
            throw new IllegalArgumentException("Список специалистов не должен быть null");
        }
        if (inputData.getFlights() == null) {
            throw new IllegalArgumentException("Список рейсов не должен быть null");
        }
    }

    private Set<YearMonth> extractAllMonths(List<Flight> flights) {
        Set<YearMonth> allMonths = new TreeSet<>();

        for (Flight flight : flights) {
            List<FlightSegment> segments = flightSplitterService.splitByDay(
                    flight.getDepartureTime(),
                    flight.getArrivalTime()
            );

            for (FlightSegment segment : segments) {
                allMonths.add(YearMonth.from(segment.getDate()));
            }
        }

        return allMonths;
    }

    private Map<Long, SpecialistWorkLog> initializeWorkLogs(List<Specialist> specialists, Set<YearMonth> allMonths) {
        Map<Long, SpecialistWorkLog> workLogs = new HashMap<>();

        for (Specialist specialist : specialists) {
            SpecialistWorkLog workLog = new SpecialistWorkLog(specialist);

            for (YearMonth month : allMonths) {
                workLog.getMonthlyData().put(month, new MonthlyAccumulation());
            }

            workLogs.put(specialist.getId(), workLog);
        }

        return workLogs;
    }

    private void processFlight(Flight flight,
                               Map<Long, Specialist> specialistsById,
                               Map<Long, SpecialistWorkLog> workLogs) {

        validateFlight(flight, specialistsById);

        List<FlightSegment> segments = flightSplitterService.splitByDay(
                flight.getDepartureTime(),
                flight.getArrivalTime()
        );

        for (Long crewId : flight.getCrewIds()) {
            SpecialistWorkLog workLog = workLogs.get(crewId);

            for (FlightSegment segment : segments) {
                addSegmentToWorkLog(workLog, segment);
            }
        }
    }

    private void validateFlight(Flight flight, Map<Long, Specialist> specialistsById) {
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не должен быть null");
        }
        if (flight.getCrewIds() == null) {
            throw new IllegalArgumentException("Идентификаторы экипажа не должны быть null");
        }

        for (Long crewId : flight.getCrewIds()) {
            if (!specialistsById.containsKey(crewId)) {
                throw new IllegalArgumentException("Идентификатор неизвестного специалиста в составе экипажа: " + crewId);
            }
        }
    }

    private void addSegmentToWorkLog(SpecialistWorkLog workLog, FlightSegment segment) {
        LocalDate date = segment.getDate();
        YearMonth month = YearMonth.from(date);
        int weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        Duration duration = segment.getDuration();

        MonthlyAccumulation accumulation = workLog.getMonthlyData()
                .computeIfAbsent(month, m -> new MonthlyAccumulation());

        accumulation.setTotalDuration(accumulation.getTotalDuration().plus(duration));

        accumulation.getDayDurations().merge(
                date,
                duration,
                Duration::plus
        );

        accumulation.getWeekDurations().merge(
                weekNumber,
                duration,
                Duration::plus
        );
    }

    private OutputData buildOutputData(Map<Long, SpecialistWorkLog> workLogs, Set<YearMonth> allMonths) {
        List<SpecialistReport> specialistReports = new ArrayList<>();

        List<SpecialistWorkLog> sortedLogs = workLogs.values().stream()
                .sorted(Comparator.comparing(log -> log.getSpecialist().getFullName()))
                .toList();

        for (SpecialistWorkLog workLog : sortedLogs) {
            Specialist specialist = workLog.getSpecialist();

            SpecialistReport specialistReport = new SpecialistReport();
            specialistReport.setId(specialist.getId());
            specialistReport.setFullName(specialist.getFullName());
            specialistReport.setPosition(specialist.getPosition());

            List<MonthlyReport> monthlyReports = new ArrayList<>();

            for (YearMonth month : allMonths) {
                MonthlyAccumulation accumulation = workLog.getMonthlyData()
                        .getOrDefault(month, new MonthlyAccumulation());

                MonthlyReport monthlyReport = buildMonthlyReport(month, accumulation);
                monthlyReports.add(monthlyReport);
            }

            specialistReport.setMonths(monthlyReports);
            specialistReports.add(specialistReport);
        }

        OutputData outputData = new OutputData();
        outputData.setSpecialists(specialistReports);
        return outputData;
    }

    private MonthlyReport buildMonthlyReport(YearMonth month, MonthlyAccumulation accumulation) {
        MonthlyReport report = new MonthlyReport();

        report.setMonth(month.toString());
        report.setFlightTimeHours(convertDurationToHours(accumulation.getTotalDuration()));
        report.setMonthlyLimitExceeded(isMonthLimitExceeded(accumulation.getTotalDuration()));
        report.setWeeklyLimitExceeded(isWeekLimitExceeded(accumulation.getWeekDurations()));
        report.setDailyLimitExceeded(isDayLimitExceeded(accumulation.getDayDurations()));

        return report;
    }

    private double convertDurationToHours(Duration duration) {
        double hours = duration.toMinutes() / 60.0;
        return Math.round(hours * 100.0) / 100.0;
    }

    private boolean isMonthLimitExceeded(Duration duration) {
        return duration.toMinutes() > MONTH_LIMIT_HOURS * 60;
    }

    private boolean isWeekLimitExceeded(Map<Integer, Duration> weekDurations) {
        return weekDurations.values().stream()
                .anyMatch(duration -> duration.toMinutes() > WEEK_LIMIT_HOURS * 60);
    }

    private boolean isDayLimitExceeded(Map<LocalDate, Duration> dayDurations) {
        return dayDurations.values().stream()
                .anyMatch(duration -> duration.toMinutes() > DAY_LIMIT_HOURS * 60);
    }
}