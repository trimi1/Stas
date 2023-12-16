package stas.thermometer.presentations;

public interface ThermometerView {
    void displayConfigName(String message);

    void displayAverageTemperature(String firstMeasurementDate, String averageTemperatureString);

    void displayAverageHumidity(String firstMeasurementDate, String averageHumidityString);

    void showAlert(double expectedMeasurement, double ecartMeasurement, String category, String typeMeasurement);

    void displayOutput(String output);

    void displayProbeName(String probeName);
}
