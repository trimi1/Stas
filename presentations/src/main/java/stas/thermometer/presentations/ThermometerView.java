package stas.thermometer.presentations;

public interface ThermometerView {
    void displayConfigName(String message);

    void displayAverageTemperature(double averageTemperature, String firstMeasurement, String format);

    void showAlert(double expectedMeasurement, double ecartMeasurement, String category, String typeMeasurement);

    void displayOutput(String output);

    void displayProbeName(String probeName);

    void displayAverageHumidity(double averageMeasurement, String firstMeasurement, String format);
}
