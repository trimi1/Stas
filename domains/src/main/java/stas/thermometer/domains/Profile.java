package stas.thermometer.domains;

import java.util.Map;

public record Profile(Map<String, Double> jalons, TypeMeasurement typeMeasurement) {}