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
    private static final double GAP_MEASUREMENT_ZERO = 0.0;

    public ThermometerPresenter(ThermometerView view, Formater formater, IRepository repository, List<Probe> probes) {
        this.view = view;
        this.formater = formater;
        this.repository = repository;
        this.probes = probes;
    }

    private Probe getCurrentProbe() {
        return probes.get(currentProbeIndex);
    }

    private Probe getCurrentProbeForMeasurement(MeasurementAndAlert measurementAndAlert){
        return probes.stream().filter(probe -> probe.getThermometerData().typeMeasurement().equals(measurementAndAlert.measurement().typeMeasurement())).findFirst().get();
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

    public String getMeasurementFormatted(MeasurementAndAlert measurementAndAlert){
        String format = getCurrentProbeForMeasurement(measurementAndAlert).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurementAndAlert.measurement().measurementValue());
    }
    public String getDateTimeFormatted(MeasurementAndAlert measurementAndAlert){
        String format = getCurrentProbeForMeasurement(measurementAndAlert).getThermometerData().getDateTimeFormat();
        return formater.getFormatter(LocalDateTime.class).format(format, measurementAndAlert.measurement().dateTime());
    }
    public String getExpectedMeasurementFormatted(MeasurementAndAlert measurementAndAlert){
        String format = getCurrentProbeForMeasurement(measurementAndAlert).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurementAndAlert.measurement().expectedMeasurement());
    }
    public String getGapMeasurementFormatted(MeasurementAndAlert measurementAndAlert){
        String format = getCurrentProbeForMeasurement(measurementAndAlert).getThermometerData().getMeasurementFormat();
        return formater.getFormatter(Double.class).format(format, measurementAndAlert.gapMeasurement());
    }

    public void displayMeasurement(MeasurementAndAlert measurementAndAlert) {
        String measurementFormatted = getMeasurementFormatted(measurementAndAlert);
        String dateTimeFormatted = getDateTimeFormatted(measurementAndAlert);
        String typeMeasurement = measurementAndAlert.measurement().typeMeasurement();

        MeasurementViewModel measurementViewModel = new MeasurementViewModel(dateTimeFormatted, measurementFormatted, typeMeasurement);
        if (getCurrentProbeForMeasurement(measurementAndAlert).getThermometerData().typeMeasurement().equals("temperature")) {view.displayOutput("|-------------------------------------------------------------------|");}
        view.displayAverageMeasurement(measurementViewModel);
    }

    private void displayIfAlert(String typeMeasurement, String categoryAlert,String expectedMeasurementFormatted, String ecartMeasurementFormatted){
        AlertViewModel alertViewModel = new AlertViewModel(typeMeasurement, categoryAlert, ecartMeasurementFormatted, expectedMeasurementFormatted);
        view.showAlert(alertViewModel);
    }

    public void saveMeasurement(MeasurementAndAlert measurementAndAlert) {
        try {
            String measurementFormatted = getMeasurementFormatted(measurementAndAlert);
            String typeMeasurement = measurementAndAlert.measurement().typeMeasurement();
            LocalDateTime dateTime = measurementAndAlert.measurement().dateTime();
            double gapMeasurement = measurementAndAlert.gapMeasurement();
            if (gapMeasurement != GAP_MEASUREMENT_ZERO) {
                String expectedMeasurementFormatted = getExpectedMeasurementFormatted(measurementAndAlert);
                String ecartMeasurementFormatted = getGapMeasurementFormatted(measurementAndAlert);
                String[] measurementsTab = {measurementFormatted, typeMeasurement, expectedMeasurementFormatted, ecartMeasurementFormatted};
                saveMeasurementWithAlert(getCurrentProbeForMeasurement(measurementAndAlert), dateTime, measurementsTab, gapMeasurement);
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
        currentProbeIndex = (currentProbeIndex + 1) % probes.size();
        view.displayProbeName(probes.get(currentProbeIndex).getThermometerData().typeMeasurement());
    }
}