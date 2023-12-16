package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.perso.exceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ThermometerPresenter implements Subscriber<Measurement, Double> {
    private final ThermometerView view;
    private final Configuration configuration;
    private final List<Probe> probes;
    private final IRepository repositoryMeasurement;
    private boolean currentProbeBoolean = false;

    public ThermometerPresenter(ThermometerView view, Configuration configuration, IRepository repositoryMeasurement, List<Probe> probes) {
        this.view = view;
        this.configuration = configuration;
        this.repositoryMeasurement = repositoryMeasurement;
        this.probes = probes;
    }

    private String formatDate(LocalDateTime date, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return date.format(formatter);
    }
    private String formatDouble(double value, String format) {
        DecimalFormat formatter = new DecimalFormat(format);
        return formatter.format(value);
    }

    public void displayAndSaveThermometer(String configName) {
        view.displayConfigName(configName);
        try {
            if (!repositoryMeasurement.isThermometerInDB(configuration.thermometerName())){
                repositoryMeasurement.saveThermometer(configuration.thermometerName());
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    private String getMeasurementFormatted(Measurement measurement) {
        return (measurement.typeMeasurement() == TypeMeasurement.TEMPERATURE) ?
                formatDouble(measurement.measurementValue(), configuration.temperatureFormat()) :
                formatDouble(measurement.measurementValue(), configuration.humidityFormat());
    }
    private String getDateTimeFormatted(Measurement measurement) {
        return formatDate(measurement.dateTime(), configuration.dateTimeFormat());
    }

    private void displayMeasurement(String measurementFormatted, String dateTimeFormatted, TypeMeasurement typeMeasurement) {
        if (typeMeasurement == TypeMeasurement.TEMPERATURE) {
            view.displayAverageTemperature(dateTimeFormatted, measurementFormatted);
        } else {
            view.displayAverageHumidity(dateTimeFormatted, measurementFormatted);
        }
    }

    public void displayAndSaveAverageMeasurement(Measurement measurement, double expectedMeasurement) {
        String measurementFormatted = getMeasurementFormatted(measurement);
        String dateTimeFormatted = getDateTimeFormatted(measurement);

        displayMeasurement(measurementFormatted, dateTimeFormatted, measurement.typeMeasurement());

        checkAverageMeasurement(measurement, expectedMeasurement, measurementFormatted);
    }

    private void checkAverageMeasurement(Measurement measurement, double expectedMeasurement, String measurementFormatted) {
        String[] alertsString = measurement.typeMeasurement() == TypeMeasurement.TEMPERATURE ? probes.get(0).getThermometerData().alertsString() : probes.get(1).getThermometerData().alertsString();
        Alert alert = new Alert(measurement.measurementValue(), expectedMeasurement, alertsString);

        String categoryAlert = alert.checkAlert();
        if (categoryAlert!=null){
            double ecartMeasurement = alert.getEcart();
            view.showAlert(expectedMeasurement, ecartMeasurement, categoryAlert, measurement.typeMeasurement().toString());
            MeasurementAlertDTO measurementAlertDTO = new MeasurementAlertDTO(measurement, measurementFormatted, configuration.thermometerName(), alert);
            saveMeasurement(measurementAlertDTO, measurementFormatted,null);
        } else {
            saveMeasurement(null, measurementFormatted, measurement);
        }
    }

    private void saveMeasurement(MeasurementAlertDTO measurementAlertDTO, String measurementFormatted, Measurement measurement) {
        try {
            if (measurementAlertDTO != null) {
                repositoryMeasurement.saveMeasurementWithAlert(measurementAlertDTO);
            } else {
                repositoryMeasurement.saveMeasurement(measurement, measurementFormatted, configuration.thermometerName());
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    @Override
    public void onNext(Measurement measurement, Double expectedMeasurement) {
        displayAndSaveAverageMeasurement(measurement, expectedMeasurement);
    }

    public void runMainLoop() throws IOException {
        try (var input = new BufferedReader(new InputStreamReader(System.in))) {
            boolean quitRequested = false;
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
        view.displayOutput("q - quit the application");
    }

    private void raiseMeasurement() {
        this.probes.get(!currentProbeBoolean ? 0 : 1).changeMeasurement('+');
    }

    private void mitigateMeasurement() {
        this.probes.get(!currentProbeBoolean ? 0 : 1).changeMeasurement('-');
    }

    private void switchProbe() {
        view.displayProbeName(!currentProbeBoolean ? "Humidité" : "Température");
        currentProbeBoolean = !currentProbeBoolean;
    }
}
