package stas.thermometer.domains;

public record MeasurementAlertDTO(Measurement measurement, String measurementFormatted, String thermometerName, Alert alert) {}
