package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.class_for_repository.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ThermometerPresenter<T> implements Subscriber<Measurement, Double>{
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

    public String formatDate(LocalDateTime date, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return date.format(formatter);
    }
    public String formatDouble(double value, String format) {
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

    private String getAlertFormatted(Double value, TypeMeasurement typeMeasurement) {
        return (typeMeasurement == TypeMeasurement.TEMPERATURE) ?
                formatDouble(value, configuration.temperatureFormat()) :
                formatDouble(value, configuration.humidityFormat());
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

    /**
     * affiche la moyenne de la mesure + check si alerte + sauvegarde la mesure
     * @param measurement : la mesure moyenne
     * @param expectedMeasurement : la mesure attendue
     */
    public void displayAndSaveAverageMeasurement(Measurement measurement, double expectedMeasurement) {
        String measurementFormatted = getMeasurementFormatted(measurement);
        String dateTimeFormatted = getDateTimeFormatted(measurement);

        displayMeasurement(measurementFormatted, dateTimeFormatted, measurement.typeMeasurement());

        checkAndSaveAlertMeasurement(measurement, expectedMeasurement, measurementFormatted);
    }

    /**
     * check la mesure et genère ou pas une alerte + sauvegarde la mesure avec ou sans alerte
     * @param measurement : la mesure moyenne
     * @param expectedMeasurement : la mesure attendue
     * @param measurementFormatted : la mesure formatée
     */
    private void checkAndSaveAlertMeasurement(Measurement measurement, double expectedMeasurement, String measurementFormatted) {
        String[] alertsString = measurement.typeMeasurement() == TypeMeasurement.TEMPERATURE ? probes.get(0).getThermometerData().alertsString() : probes.get(1).getThermometerData().alertsString();
        Alert alert = new Alert(measurement.measurementValue(), expectedMeasurement, alertsString);

        String categoryAlert = alert.checkAlert();
        MeasurementDB measurementDB = new MeasurementDB(measurement.typeMeasurement().toString(), measurement.dateTime(), measurementFormatted, configuration.thermometerName());
        if (categoryAlert!=null){
            String ecartMeasurement = getAlertFormatted(alert.getEcart(), measurement.typeMeasurement());
            String expectedMeasurementFormatted = getAlertFormatted(expectedMeasurement, measurement.typeMeasurement());
            view.showAlert(expectedMeasurementFormatted, ecartMeasurement, categoryAlert, measurement.typeMeasurement().toString());
            AlertDB alertDB = new AlertDB(ecartMeasurement, expectedMeasurementFormatted, categoryAlert);
            MeasurementAlertDB measurementAlertDB = new MeasurementAlertDB(measurementDB, alertDB);
            saveMeasurementProcess(measurementAlertDB);
        } else {
            saveMeasurementProcess(measurementDB);
        }
    }
    /**
     * Sauvegarde la mesure dans la BD avec ou sans alerte
     * @param measurement : la mesure (avec ou sans alerte) à sauvegarder
     */
    private void saveMeasurementProcess(Object measurement) {
        try {
            if (measurement instanceof MeasurementAlertDB) {
                repositoryMeasurement.saveMeasurementWithAlert((MeasurementAlertDB) measurement);
            } else {
                repositoryMeasurement.saveMeasurement((MeasurementDB) measurement);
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
        view.displayOutput("s - Switch the probe");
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
