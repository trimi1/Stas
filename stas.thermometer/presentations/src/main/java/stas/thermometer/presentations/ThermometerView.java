package stas.thermometer.presentations;

public interface ThermometerView {
    void displayConfigName(String message);

    void displayAverageMeasurement(MeasurementViewModel measurementViewModel);

    void showAlert(AlertViewModel alertViewModel);

    void showNoAlert();

    void showAlertPeriod(String message);

    void displayOutput(String output);

    void displayProbeName(String probeName);
}
