package stas.thermometer.views;

import stas.thermometer.presentations.ThermometerView;
import stas.thermometer.presentations.AlertViewModel;
import stas.thermometer.presentations.MeasurementViewModel;

public class ConsoleThermometerView implements ThermometerView {

    public ConsoleThermometerView() {
    }

    @Override
    public void displayConfigName(String configName){
        System.out.printf("\n|||||\n***** Le nom du thermometre est %s\n|||||\n", configName);
    }

    @Override
    public void displayAverageMeasurement(MeasurementViewModel measurementViewModel) {
        String typeMesureUpperLowerCase = measurementViewModel.typeMeasurement().substring(0, 1).toUpperCase() + measurementViewModel.typeMeasurement().substring(1).toLowerCase();
        System.out.printf("\n%.23s |--| %s moyenne: %s\n", measurementViewModel.dateTime(), typeMesureUpperLowerCase, measurementViewModel.measurementValue());
    }

    @Override
    public void showAlert(AlertViewModel alertViewModel) {
        System.out.printf("ALERTE %s : %s   |--| Ecart : %s |--| Attendue : %s\n", alertViewModel.typeMeasurement(), alertViewModel.categoryAlert(), alertViewModel.ecartMeasurement(), alertViewModel.expectedMeasurement());
    }

    @Override
    public void showNoAlert() {
        System.out.println("PAS D'ALERTE.");
    }

    @Override
    public void showAlertPeriod(String message) {
        System.out.println(message);
    }

    @Override
    public void displayOutput(String output) {
        System.out.println(output);
    }

    @Override
    public void displayProbeName(String probeName) {
        System.out.printf("SONDE %s RELATIVE SELECTIONNEE\n", probeName.toUpperCase());
    }
}