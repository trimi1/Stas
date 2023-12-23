package stas.thermometer.infrastructures.dto;

import java.sql.Timestamp;

public record MeasurementDTO(String typeMeasurement, String measurementValue, Timestamp dateTime) {}
