package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public class ThermometerPresenter implements Subscriber<Measurement>{
    private final ThermometerView view;
    private final Formater formater;
    private final List<Probe> probes;
    private final IRepository repository;
    private int currentProbeIndex = 0;

    public ThermometerPresenter(ThermometerView view, Formater formater, IRepository repository, List<Probe> probes) {
        this.view = view;
        this.formater = formater;
        this.repository = repository;
        this.probes = probes;
    }

    @Override
    public void onNext(Measurement measurement, Alert alert) {
        displayMeasurement(measurement, alert);

        if (alert == null) {
            saveMeasurement(measurement);
        } else {
            displayAndSaveMeasurementWithAlert(measurement, alert);
        }
    }

    //-----------------METHODES DE RECUPERATION DES DONNEES-----------------\\
    private Probe getCurrentProbeFromIndex() {
        return probes.get(currentProbeIndex);
    }

    private Probe getProbeByMeasurementType(Measurement measurement){
        return probes.stream().filter(probe -> probe.getThermometerData().typeMeasurement().equals(measurement.typeMeasurement())).findFirst().get();
    }

    private String getCategoryAlert(Measurement measurement, Alert alert) {
        String[] alertsString = getProbeByMeasurementType(measurement).getThermometerData().alertsString();
        return alert.isAlertPositive() ? alertsString[1] : alertsString[0];
    }

    //-----------------METHODES DE FORMATTAGE DES DONNEES-----------------\\
    public String getMeasurementFormatted(Measurement measurement){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurement.measurementValue());
    }
    public String getDateTimeFormatted(Measurement measurement){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getDateTimeFormat();
        return formater.getFormatter(LocalDateTime.class).format(format, measurement.dateTime());
    }
    public String getExpectedMeasurementFormatted(Measurement measurement){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurement.expectedMeasurement());
    }
    public String getGapMeasurementFormatted(Measurement measurement, Alert alert){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, alert.gapMeasurement());
    }

    //-----------------METHODES DE SAUVEGARDE/AFFICHAGE DES DONNEES-----------------\\
    public void displayAndSaveThermometer() throws SQLException {
        view.displayConfigName(repository.getThermometerName());
        try {
            if (!repository.isThermometerInDB()){
                repository.saveThermometer();
            } else {
                repository.setThermometerOff(repository.getThermometerName(), true);
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    public void displayMeasurement(Measurement measurement, Alert alert) {
        String measurementFormatted = getMeasurementFormatted(measurement);
        String dateTimeFormatted = getDateTimeFormatted(measurement);
        String typeMeasurement = measurement.typeMeasurement();

        MeasurementViewModel measurementViewModel = new MeasurementViewModel(dateTimeFormatted, measurementFormatted, typeMeasurement);
        if (getProbeByMeasurementType(measurement).equals(probes.get(0))) {view.displayOutput("\n|-------------------------------------------------------------------|");}
        view.displayAverageMeasurement(measurementViewModel);
        if (alert == null) {
            view.showNoAlert();
        }
    }

    public void saveMeasurement(Measurement measurement) {
        try {
            String measurementFormatted = getMeasurementFormatted(measurement);
            String typeMeasurement = measurement.typeMeasurement();
            LocalDateTime dateTime = measurement.dateTime();
            repository.saveMeasurement(typeMeasurement, measurementFormatted, dateTime);
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    private void displayIfAlert(String typeMeasurement, String categoryAlert,String expectedMeasurementFormatted, String ecartMeasurementFormatted){
        AlertViewModel alertViewModel = new AlertViewModel(typeMeasurement, categoryAlert, ecartMeasurementFormatted, expectedMeasurementFormatted);
        view.showAlert(alertViewModel);
    }

    private void displayAndSaveMeasurementWithAlert(Measurement measurement, Alert alert) {
        try {
            String categoryAlert = getCategoryAlert(measurement, alert);
            String alertMessage = "ALERT " + categoryAlert.toUpperCase(Locale.ROOT);
            LocalDateTime start_alert_datetime = alert.dateTimesAlert()[0];
            LocalDateTime last_updated_datetime = alert.dateTimesAlert()[1];
            LocalDateTime end_alert_datetime = alert.dateTimesAlert()[2];

            //Affichage de l'alerte
            displayIfAlert(measurement.typeMeasurement(), categoryAlert, getExpectedMeasurementFormatted(measurement), getGapMeasurementFormatted(measurement, alert));
            view.showAlertPeriod(formater.alertFormat(alert, categoryAlert, getProbeByMeasurementType(measurement).getThermometerData().getDateTimeFormat()));

            //Tableaux pour la sauvegarde
            String[] measurementsTab = {measurement.typeMeasurement(), getMeasurementFormatted(measurement)};
            String[] alertsTab = {measurement.typeMeasurement(), alertMessage, String.valueOf(alert.duration())};
            LocalDateTime[] dateTimeTab = {measurement.dateTime(), start_alert_datetime, last_updated_datetime, end_alert_datetime};

            //Sauvegarde
            repository.saveMeasurementWithAlert(measurementsTab, alertsTab, dateTimeTab, alert.isAlertFinished());
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    //-----------------MENU DE L'APPLICATION-----------------\\
    public void runMainLoop() throws IOException {
        try (var input = new BufferedReader(new InputStreamReader(System.in))) {
            boolean quitRequested;
            do {
                view.displayOutput("> ");
                String cmd = input.readLine();
                quitRequested = processCommand(cmd.strip());
            } while (!quitRequested);
        } catch (IOException e) {
            throw new IOException("Error while getting the standard input stream");
        }
    }

    private boolean processCommand(String cmd) {
        return switch (cmd) {
            case "h" -> {
                displayHelp();
                yield false;
            }
            case "q" -> {
                setThermometerOffInDb();
                yield true;
            }
            case "r" -> {
                raiseMeasurement();
                yield false;
            }
            case "m" -> {
                mitigateMeasurement();
                yield false;
            }
            case "s" -> {
                switchProbe();
                yield false;
            }
            default -> false;
        };
    }

    private void setThermometerOffInDb(){
        try {
            repository.setThermometerOff(repository.getThermometerName(), false);
        } catch (UnableToInsertDataException | SQLException e) {
            view.displayOutput(e.getMessage());
        }
    }

    private void displayHelp() {
        view.displayOutput("h - List the commands");
        view.displayOutput("m - Mitigate the generated measurementValue");
        view.displayOutput("r - Raise the generated measurementValue");
        view.displayOutput("s - Switch the probe");
        view.displayOutput("q - quit the application");
    }

    private void raiseMeasurement() {
        getCurrentProbeFromIndex().changeMeasurement('+');
    }

    private void mitigateMeasurement() {
        getCurrentProbeFromIndex().changeMeasurement('-');
    }

    private void switchProbe() {
        currentProbeIndex = (currentProbeIndex + 1) % probes.size();
        view.displayProbeName(probes.get(currentProbeIndex).getThermometerData().typeMeasurement());
    }
}