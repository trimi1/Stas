package stas.thermometer.domains;
import java.time.LocalDateTime;
public record Measurement(double temperature, LocalDateTime dateTime, TypeMeasurement typeMeasurement){}