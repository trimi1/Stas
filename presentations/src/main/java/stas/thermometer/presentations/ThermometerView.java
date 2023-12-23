package stas.thermometer.presentations;

public interface ThermometerView {
    void displayConfigName(String message);

    void displayAverageMeasurement(MeasurementViewModel measurementViewModel);

    void showAlert(AlertViewModel alertViewModel);

    void displayOutput(String output);

    void displayProbeName(String probeName);
}
