package com.flight.flight_time_tracker.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.flight.flight_time_tracker.model.input.InputData;

import java.io.File;
import java.io.IOException;

public class JsonReader {

    private final ObjectMapper objectMapper;

    public JsonReader() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public InputData read(String filePath) {
        try {
            return objectMapper.readValue(new File(filePath), InputData.class);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать входной JSON-файл: " + filePath, e);
        }
    }
}