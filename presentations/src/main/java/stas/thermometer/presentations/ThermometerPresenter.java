package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.List;

public class ThermometerPresenter implements Subscriber<MeasurementAndAlert>{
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

    private Probe getCurrentProbe() {
        return probes.get(currentProbeIndex);
    }

    public void displayAndSaveThermometer() {
        view.displayConfigName(repository.getThermometerName());
        try {
            if (!repository.isThermometerInDB()){
                repository.saveThermometer();
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    private String getMeasurementFormatted(MeasurementAndAlert measurementAndAlert){
        return formater.getFormatter(Double.class).format(getCurrentProbe().getThermometerData().getMeasurementFormat(), measurementAndAlert.measurement().measurementValue());
    }
    private String getDateTimeFormatted(MeasurementAndAlert measurementAndAlert){
        return formater.getFormatter(LocalDateTime.class).format(getCurrentProbe().getThermometerData().getDateTimeFormat(), measurementAndAlert.measurement().dateTime());
    }
    private String getExpectedMeasurementFormatted(MeasurementAndAlert measurementAndAlert){
        return formater.getFormatter(Double.class).format(getCurrentProbe().getThermometerData().getMeasurementFormat(), measurementAndAlert.getExpectedMeasurement());
    }
    private String getGapMeasurementFormatted(double gapMeasurement){
        return formater.getFormatter(Double.class).format(getCurrentProbe().getThermometerData().getMeasurementFormat(), gapMeasurement);
    }

    private void displayMeasurement(MeasurementAndAlert measurementAndAlert) {
        String measurementFormatted = getMeasurementFormatted(measurementAndAlert);
        String dateTimeFormatted = getDateTimeFormatted(measurementAndAlert);
        String typeMeasurement = measurementAndAlert.measurement().typeMeasurement();

        MeasurementViewModel measurementViewModel = new MeasurementViewModel(dateTimeFormatted, measurementFormatted, typeMeasurement);
        view.displayAverageMeasurement(measurementViewModel); if (currentProbeIndex == probes.size()) {view.displayOutput("|-------------------------------------------------------------------|");}
    }

    private void displayIfAlert(String typeMeasurement, String categoryAlert,String expectedMeasurementFormatted, String ecartMeasurementFormatted){
        AlertViewModel alertViewModel = new AlertViewModel(typeMeasurement, categoryAlert, ecartMeasurementFormatted, expectedMeasurementFormatted);
        view.showAlert(alertViewModel);
    }

    private void saveMeasurement(MeasurementAndAlert measurementAndAlert) {
        try {
            String measurementFormatted = getMeasurementFormatted(measurementAndAlert);
            String dateTimeFormatted = getDateTimeFormatted(measurementAndAlert);
            String typeMeasurement = measurementAndAlert.measurement().typeMeasurement();
            double gapMeasurement = measurementAndAlert.gapMeasurement();
            if (gapMeasurement != 0) {
                String expectedMeasurementFormatted = getExpectedMeasurementFormatted(measurementAndAlert);
                String[] measurementsTab = {measurementFormatted, dateTimeFormatted, typeMeasurement, expectedMeasurementFormatted};
                saveMeasurementWithAlert(measurementsTab, gapMeasurement);
            } else {
                repository.saveMeasurement(typeMeasurement, measurementFormatted, dateTimeFormatted);
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    private void saveMeasurementWithAlert(String[] measurementAndAlertList, double gapMeasurement) throws UnableToInsertDataException {
        String measurementFormatted = measurementAndAlertList[0];
        String dateTimeFormatted = measurementAndAlertList[1];
        String typeMeasurement = measurementAndAlertList[2];
        String expectedMeasurementFormatted = measurementAndAlertList[3];
        String[] alertsString = getCurrentProbe().getThermometerData().alertsString();
        String categoryAlert = gapMeasurement > 0 ? alertsString[0] : alertsString[1];
        String ecartMeasurementFormatted = getGapMeasurementFormatted(gapMeasurement);
        displayIfAlert(typeMeasurement, categoryAlert, expectedMeasurementFormatted, ecartMeasurementFormatted);
        String[] measurementsAndAlertTab = {typeMeasurement, measurementFormatted, dateTimeFormatted, ecartMeasurementFormatted, expectedMeasurementFormatted, categoryAlert};
        repository.saveMeasurementWithAlert(measurementsAndAlertTab);
    }

    @Override
    public void onNext(MeasurementAndAlert measurementAndAlert) {
        displayMeasurement(measurementAndAlert);
        saveMeasurement(measurementAndAlert);
    }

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
        getCurrentProbe().changeMeasurement('+');
    }

    private void mitigateMeasurement() {
        getCurrentProbe().changeMeasurement('-');
    }

    private void switchProbe() {
        view.displayProbeName(probes.get(currentProbeIndex).getThermometerData().typeMeasurement());
        currentProbeIndex = (currentProbeIndex + 1) % probes.size();
    }
}