package stas.thermometer.domains;

public record MeasurementChangeCommand(String ProbeType, boolean IsIncrease) {}
