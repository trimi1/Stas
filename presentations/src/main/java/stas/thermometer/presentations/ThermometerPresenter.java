package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ThermometerPresenter implements Subscriber<Measurement>{
    private final ThermometerView view;
    private final Formater formater;
    private final List<Probe> probes;
    private final IRepository repository;
    private int currentProbeIndex = 0;
    private static final double GAP_MEASUREMENT_ZERO = 0.0;

    public ThermometerPresenter(ThermometerView view, Formater formater, IRepository repository, List<Probe> probes) {
        this.view = view;
        this.formater = formater;
        this.repository = repository;
        this.probes = probes;
    }

    private Probe getCurrentProbeFromIndex() {
        return probes.get(currentProbeIndex);
    }

//    private Probe getProbeByMeasurementType(MeasurementAndAlert measurementAndAlert){
//        return probes.stream().filter(probe -> probe.getThermometerData().typeMeasurement().equals(measurementAndAlert.measurement().typeMeasurement())).findFirst().get();
//    }

    private Probe getProbeByMeasurementType(Measurement measurement){
        return probes.stream().filter(probe -> probe.getThermometerData().typeMeasurement().equals(measurement.typeMeasurement())).findFirst().get();
    }

    public void displayAndSaveThermometer() throws SQLException {
        view.displayConfigName(repository.getThermometerName());
        try {
            if (!repository.isThermometerInDB()){
                repository.saveThermometer();
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    public String getMeasurementFormatted(Measurement measurement){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurement.measurementValue());
    }
    public String getDateTimeFormatted(Measurement measurement){
        String format = getProbeByMeasurementType(measurement).getThermometerData().getDateTimeFormat();
        //TODO :AOUT: RAJOUTER LE NOMBRE DE SECONDES EN FONCTION DU NOMBRE D'APPARITION DE L'ALERTE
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

    public void displayMeasurement(Measurement measurement) {
        String measurementFormatted = getMeasurementFormatted(measurement);
        String dateTimeFormatted = getDateTimeFormatted(measurement);
        String typeMeasurement = measurement.typeMeasurement();

        MeasurementViewModel measurementViewModel = new MeasurementViewModel(dateTimeFormatted, measurementFormatted, typeMeasurement);
        if (getProbeByMeasurementType(measurement).equals(probes.get(0))) {view.displayOutput("|-------------------------------------------------------------------|");}
        view.displayAverageMeasurement(measurementViewModel);
    }

    private void displayIfAlert(String typeMeasurement, String categoryAlert,String expectedMeasurementFormatted, String ecartMeasurementFormatted){
        AlertViewModel alertViewModel = new AlertViewModel(typeMeasurement, categoryAlert, ecartMeasurementFormatted, expectedMeasurementFormatted);
        view.showAlert(alertViewModel);
    }

    public void saveMeasurement(Measurement measurement, Alert alert) {
            try {
                String measurementFormatted = getMeasurementFormatted(measurement);
                String typeMeasurement = measurement.typeMeasurement();
                LocalDateTime dateTime = measurement.dateTime();
                double gapMeasurement = alert.gapMeasurement();
                if (gapMeasurement != GAP_MEASUREMENT_ZERO) {
                    String expectedMeasurementFormatted = getExpectedMeasurementFormatted(measurement);
                    String ecartMeasurementFormatted = getGapMeasurementFormatted(measurement, alert);
                    String[] measurementsTab = {measurementFormatted, typeMeasurement, expectedMeasurementFormatted, ecartMeasurementFormatted};
                    saveMeasurementWithAlert(getProbeByMeasurementType(measurement), dateTime, measurementsTab, gapMeasurement);
                } else {
                    repository.saveMeasurement(typeMeasurement, measurementFormatted, dateTime);
                }
            } catch (UnableToInsertDataException e) {
                view.displayOutput(e.getMessage());
            }
    }

    private void saveMeasurementWithAlert(Probe currentProbeForMeasurement, LocalDateTime dateTime, String[] measurementAndAlertList, double gapMeasurement) throws UnableToInsertDataException {
        String measurementFormatted = measurementAndAlertList[0];
        String typeMeasurement = measurementAndAlertList[1];
        String expectedMeasurementFormatted = measurementAndAlertList[2];
        String ecartMeasurementFormatted = measurementAndAlertList[3];

        String[] alertsString = currentProbeForMeasurement.getThermometerData().alertsString();
        String categoryAlert = gapMeasurement > 0 ? alertsString[1] : alertsString[0];

        displayIfAlert(typeMeasurement, categoryAlert, expectedMeasurementFormatted, ecartMeasurementFormatted);

        String[] measurementsAndAlertTab = {typeMeasurement, measurementFormatted, ecartMeasurementFormatted, expectedMeasurementFormatted, categoryAlert};
        repository.saveMeasurementWithAlert(measurementsAndAlertTab, dateTime);
    }

    @Override
    public void onNext(Measurement measurement, Alert alert) {
        //TODO OK:AOUT: MODIFER LA METHODE onNext() POUR FAIRE PASSER EN PARAMETRE les records Measurement et Alert
/*
        System.out.println("|||||||||||||||||||||||\n--------------------");
        System.out.println("Measurement : \n measurementValue : " + measurement.measurementValue() + "\n dateTime : " + formater.getFormatter(LocalDateTime.class).format("dd/MM/yyyy HH:mm:ss", measurement.dateTime()) + "\n expectedMeasurement : " + measurement.expectedMeasurement() + "\n typeMeasurement : " + measurement.typeMeasurement().toUpperCase());

        if (alert != null) {
            System.out.println("|----|");
            String startAlertDatetimeFormatted = alert.dateTimesAlert()[0] != null ? formater.getFormatter(LocalDateTime.class).format("dd/MM/yyyy HH:mm:ss", alert.dateTimesAlert()[0]) : "null";
            String lastUpdatedDatetimeFormatted = alert.dateTimesAlert()[1] != null ? formater.getFormatter(LocalDateTime.class).format("dd/MM/yyyy HH:mm:ss", alert.dateTimesAlert()[1]) : "null";
            String endAlertDatetimeFormatted = alert.dateTimesAlert()[2] != null ? formater.getFormatter(LocalDateTime.class).format("dd/MM/yyyy HH:mm:ss", alert.dateTimesAlert()[2]) : "null";

            System.out.println("Alert : \n gapMeasurement : " + alert.gapMeasurement() + "\n isAlertPositive : " + alert.isAlertPositive() + "\n isAlertFinished : " + alert.isAlertFinished() + "\n duration : " + alert.duration() + "\n startAlertDatetime : " + startAlertDatetimeFormatted + "\n lastUpdatedDatetime : " + lastUpdatedDatetimeFormatted + "\n endAlertDatetime : " + endAlertDatetimeFormatted);
            System.out.println("--------------------");
        }
*/

        displayMeasurement(measurement);
        if (alert != null) {
            saveMeasurement(measurement, alert);
        }
    }

    ///////// MENU \\\\\\\\\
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
            case "q" -> true;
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