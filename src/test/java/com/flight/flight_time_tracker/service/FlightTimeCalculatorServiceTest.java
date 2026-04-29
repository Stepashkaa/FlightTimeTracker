package com.flight.flight_time_tracker.service;

import com.flight.flight_time_tracker.model.input.Flight;
import com.flight.flight_time_tracker.model.input.InputData;
import com.flight.flight_time_tracker.model.input.Specialist;
import com.flight.flight_time_tracker.model.output.MonthlyReport;
import com.flight.flight_time_tracker.model.output.OutputData;
import com.flight.flight_time_tracker.model.output.SpecialistReport;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightTimeCalculatorServiceTest {

    private final FlightTimeCalculatorService calculatorService = new FlightTimeCalculatorService();

    @Test
    void calculate_shouldCalculateFlightTimeForEachCrewMember() {
        Specialist specialist1 = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");
        Specialist specialist2 = createSpecialist(2L, "Лобашов Иван Дмитриевич", "Второй пилот");

        Flight flight = createFlight(
                LocalDateTime.of(2021, 1, 10, 8, 0),
                LocalDateTime.of(2021, 1, 10, 12, 0),
                List.of(1L, 2L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist1, specialist2));
        inputData.setFlights(List.of(flight));

        OutputData outputData = calculatorService.calculate(inputData);

        assertEquals(2, outputData.getSpecialists().size());

        for (SpecialistReport report : outputData.getSpecialists()) {
            assertEquals(1, report.getMonths().size());
            assertEquals("2021-01", report.getMonths().get(0).getMonth());
            assertEquals(4.0, report.getMonths().get(0).getFlightTimeHours());
        }
    }

    @Test
    void calculate_shouldAddZeroHoursForMonthWithoutFlightsForSpecialist() {
        Specialist specialist1 = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");
        Specialist specialist2 = createSpecialist(2L, "Лобашов Иван Дмитриевич", "Второй пилот");

        Flight januaryFlight = createFlight(
                LocalDateTime.of(2021, 1, 10, 8, 0),
                LocalDateTime.of(2021, 1, 10, 12, 0),
                List.of(1L, 2L)
        );

        Flight februaryFlight = createFlight(
                LocalDateTime.of(2021, 2, 10, 8, 0),
                LocalDateTime.of(2021, 2, 10, 10, 0),
                List.of(1L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist1, specialist2));
        inputData.setFlights(List.of(januaryFlight, februaryFlight));

        OutputData outputData = calculatorService.calculate(inputData);

        SpecialistReport petrovReport = findReportById(outputData, 2L);

        assertEquals(2, petrovReport.getMonths().size());

        MonthlyReport februaryReport = petrovReport.getMonths().stream()
                .filter(month -> month.getMonth().equals("2021-02"))
                .findFirst()
                .orElseThrow();

        assertEquals(0.0, februaryReport.getFlightTimeHours());
    }

    @Test
    void calculate_shouldSetDailyLimitExceeded_whenDayMoreThanEightHours() {
        Specialist specialist = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");

        Flight flight = createFlight(
                LocalDateTime.of(2021, 1, 10, 8, 0),
                LocalDateTime.of(2021, 1, 10, 17, 0),
                List.of(1L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist));
        inputData.setFlights(List.of(flight));

        OutputData outputData = calculatorService.calculate(inputData);

        MonthlyReport report = outputData.getSpecialists().get(0).getMonths().get(0);

        assertTrue(report.isDailyLimitExceeded());
        assertFalse(report.isWeeklyLimitExceeded());
        assertFalse(report.isMonthlyLimitExceeded());
    }

    @Test
    void calculate_shouldSetWeeklyLimitExceeded_whenWeekMoreThanThirtySixHours() {
        Specialist specialist = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");

        Flight flight1 = createFlight(
                LocalDateTime.of(2021, 1, 4, 8, 0),
                LocalDateTime.of(2021, 1, 4, 16, 0),
                List.of(1L)
        );

        Flight flight2 = createFlight(
                LocalDateTime.of(2021, 1, 5, 8, 0),
                LocalDateTime.of(2021, 1, 5, 16, 0),
                List.of(1L)
        );

        Flight flight3 = createFlight(
                LocalDateTime.of(2021, 1, 6, 8, 0),
                LocalDateTime.of(2021, 1, 6, 16, 0),
                List.of(1L)
        );

        Flight flight4 = createFlight(
                LocalDateTime.of(2021, 1, 7, 8, 0),
                LocalDateTime.of(2021, 1, 7, 16, 0),
                List.of(1L)
        );

        Flight flight5 = createFlight(
                LocalDateTime.of(2021, 1, 8, 8, 0),
                LocalDateTime.of(2021, 1, 8, 13, 0),
                List.of(1L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist));
        inputData.setFlights(List.of(flight1, flight2, flight3, flight4, flight5));

        OutputData outputData = calculatorService.calculate(inputData);

        MonthlyReport report = outputData.getSpecialists().get(0).getMonths().get(0);

        assertTrue(report.isWeeklyLimitExceeded());
        assertFalse(report.isMonthlyLimitExceeded());
    }

    @Test
    void calculate_shouldSetMonthlyLimitExceeded_whenMonthMoreThanEightyHours() {
        Specialist specialist = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");

        Flight flight1 = createFlight(
                LocalDateTime.of(2021, 1, 1, 8, 0),
                LocalDateTime.of(2021, 1, 1, 18, 0),
                List.of(1L)
        );

        Flight flight2 = createFlight(
                LocalDateTime.of(2021, 1, 2, 8, 0),
                LocalDateTime.of(2021, 1, 2, 18, 0),
                List.of(1L)
        );

        Flight flight3 = createFlight(
                LocalDateTime.of(2021, 1, 3, 8, 0),
                LocalDateTime.of(2021, 1, 3, 18, 0),
                List.of(1L)
        );

        Flight flight4 = createFlight(
                LocalDateTime.of(2021, 1, 4, 8, 0),
                LocalDateTime.of(2021, 1, 4, 18, 0),
                List.of(1L)
        );

        Flight flight5 = createFlight(
                LocalDateTime.of(2021, 1, 5, 8, 0),
                LocalDateTime.of(2021, 1, 5, 18, 0),
                List.of(1L)
        );

        Flight flight6 = createFlight(
                LocalDateTime.of(2021, 1, 6, 8, 0),
                LocalDateTime.of(2021, 1, 6, 18, 0),
                List.of(1L)
        );

        Flight flight7 = createFlight(
                LocalDateTime.of(2021, 1, 7, 8, 0),
                LocalDateTime.of(2021, 1, 7, 18, 0),
                List.of(1L)
        );

        Flight flight8 = createFlight(
                LocalDateTime.of(2021, 1, 8, 8, 0),
                LocalDateTime.of(2021, 1, 8, 18, 0),
                List.of(1L)
        );

        Flight flight9 = createFlight(
                LocalDateTime.of(2021, 1, 9, 8, 0),
                LocalDateTime.of(2021, 1, 9, 9, 0),
                List.of(1L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist));
        inputData.setFlights(List.of(
                flight1, flight2, flight3, flight4, flight5,
                flight6, flight7, flight8, flight9
        ));

        OutputData outputData = calculatorService.calculate(inputData);

        MonthlyReport report = outputData.getSpecialists().get(0).getMonths().get(0);

        assertEquals(81.0, report.getFlightTimeHours());
        assertTrue(report.isMonthlyLimitExceeded());
    }

    @Test
    void calculate_shouldThrowException_whenCrewContainsUnknownSpecialistId() {
        Specialist specialist = createSpecialist(1L, "Афанасьев Степан Сергеевич", "КВС");

        Flight flight = createFlight(
                LocalDateTime.of(2021, 1, 10, 8, 0),
                LocalDateTime.of(2021, 1, 10, 12, 0),
                List.of(1L, 999L)
        );

        InputData inputData = new InputData();
        inputData.setSpecialists(List.of(specialist));
        inputData.setFlights(List.of(flight));

        assertThrows(IllegalArgumentException.class,
                () -> calculatorService.calculate(inputData));
    }

    private Specialist createSpecialist(Long id, String fullName, String position) {
        Specialist specialist = new Specialist();
        specialist.setId(id);
        specialist.setFullName(fullName);
        specialist.setPosition(position);
        return specialist;
    }

    private Flight createFlight(LocalDateTime departureTime,
                                LocalDateTime arrivalTime,
                                List<Long> crewIds) {
        Flight flight = new Flight();
        flight.setAircraftType("Airbus A320");
        flight.setAircraftNumber("RA-12345");
        flight.setDepartureTime(departureTime);
        flight.setArrivalTime(arrivalTime);
        flight.setDepartureAirport("Ульяновск");
        flight.setArrivalAirport("Москва");
        flight.setCrewIds(crewIds);
        return flight;
    }

    private SpecialistReport findReportById(OutputData outputData, Long id) {
        return outputData.getSpecialists().stream()
                .filter(report -> report.getId() == id)
                .findFirst()
                .orElseThrow();
    }
}
