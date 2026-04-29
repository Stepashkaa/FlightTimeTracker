package com.flight.flight_time_tracker;

import com.flight.flight_time_tracker.model.input.InputData;
import com.flight.flight_time_tracker.model.output.OutputData;
import com.flight.flight_time_tracker.service.FlightTimeCalculatorService;
import com.flight.flight_time_tracker.util.JsonReader;
import com.flight.flight_time_tracker.util.JsonWriter;

public class FlightTimeTrackerApplication {

    public static void main(String[] args) {
        String inputPath = "src/main/resources/input-data.json";
        String outputPath = "output/result.json";

        JsonReader jsonReader = new JsonReader();
        JsonWriter jsonWriter = new JsonWriter();
        FlightTimeCalculatorService calculatorService = new FlightTimeCalculatorService();

        InputData inputData = jsonReader.read(inputPath);
        OutputData outputData = calculatorService.calculate(inputData);
        jsonWriter.write(outputPath, outputData);

        System.out.println("Обработка успешно завершена.");
        System.out.println("Входной файл: " + inputPath);
        System.out.println("Выходной файл: " + outputPath);
    }
}
