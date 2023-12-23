package stas.thermometer.domains;

public record MeasurementAndAlert(Measurement measurement, double gapMeasurement) {
    public double getExpectedMeasurement() {
        return measurement().expectedMeasurement();
    }

    public String getTypeMeasurement() {
        return measurement().typeMeasurement();
    }
}