package stas.thermometer.presentations;

public interface ThermometerView {
    void displayConfigName(String message);

    void displayAverageTemperature(String firstMeasurementDate, String averageTemperatureString);

    void displayAverageHumidity(String firstMeasurementDate, String averageHumidityString);

    void showAlert(String expectedMeasurement, String ecartMeasurement, String category, String typeMeasurement);

    void displayOutput(String output);

    void displayProbeName(String probeName);
}
