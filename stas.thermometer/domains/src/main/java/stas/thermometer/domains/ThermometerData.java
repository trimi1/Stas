package stas.thermometer.domains;

import java.util.List;

public record ThermometerData(String typeMeasurement, List<Double> jalons, String[] formats, double[] valuesMeasurement, String[] alertsString) {
    public double getIncrementValue() {
        return valuesMeasurement[0];
    }

    public double getErrorValue() {
        return valuesMeasurement[1];
    }

    public String getDateTimeFormat() {
        return formats[0];
    }

    public String getMeasurementFormat() {
        return formats[1];
    }
}