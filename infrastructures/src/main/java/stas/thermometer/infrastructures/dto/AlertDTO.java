package stas.thermometer.infrastructures.dto;

public record AlertDTO(String gapMeasurement, String expectedMeasurement, String alertMessage) {}
