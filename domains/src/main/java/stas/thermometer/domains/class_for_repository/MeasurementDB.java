package stas.thermometer.domains.class_for_repository;

import java.time.LocalDateTime;

public record MeasurementDB(String typeMeasurement, LocalDateTime dateTime, String measurementValue, String thermometerName) {}
