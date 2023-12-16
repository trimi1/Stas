package stas.thermometer.domains;

import java.util.List;

public record ThermometerData(TypeMeasurement typeMeasurement, List<Double> jalons, double[] valuesMeasurement, String[] alertsString) {
    public double getValueToChange() {
        return valuesMeasurement[0];
    }

    public double getValueToError() {
        return valuesMeasurement[1];
    }
}