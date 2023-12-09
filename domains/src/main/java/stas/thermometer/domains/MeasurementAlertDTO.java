package stas.thermometer.domains;

public record MeasurementAlertDTO(Measurement measurement, String thermometerName, Alert alert) {}
