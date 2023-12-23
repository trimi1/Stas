package stas.thermometer.domains;
import java.time.LocalDateTime;
public record Measurement(double measurementValue, LocalDateTime dateTime, double expectedMeasurement, String typeMeasurement){}