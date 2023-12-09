package stas.thermometer.presentations;

import stas.thermometer.domains.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ThermometerPresenter implements Subscriber<Measurement, Double> {
    private final ThermometerView view;
    private final Configuration configuration;
    private List<Probe> probes;
    private final IRepository repositoryMeasurement;

    public ThermometerPresenter(ThermometerView view, Configuration configuration, IRepository repositoryMeasurement) {
        this.view = view;
        this.configuration = configuration;
        this.repositoryMeasurement = repositoryMeasurement;
    }

    public void setProbeToPresenter(List<Probe> probes) {
        this.probes = probes;
    }

    public void displayConfigName(String configName) {
        view.displayConfigName(configName);
    }

    public void presentAverageTemperature(Measurement measurement, double expectedMeasurement) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(configuration.dateTimeFormat());

        double averageMeasurement = measurement.temperature();
        if (measurement.typeMeasurement() == TypeMeasurement.TEMPERATURE) {
            view.displayAverageTemperature(averageMeasurement, measurement.dateTime().format(formatter), configuration.temperatureFormat());
        } else {
            view.displayAverageHumidity(averageMeasurement, measurement.dateTime().format(formatter), configuration.humidityFormat());
        }
        checkAverageMeasurement(averageMeasurement, expectedMeasurement, measurement);
    }

    private void checkAverageMeasurement(double averageMeasurement, double expectedMeasurement, Measurement measurement) {
        Alert alert = new Alert(averageMeasurement, expectedMeasurement, measurement.typeMeasurement());
        String categoryAlert = alert.checkAlert();
        //int thermometerId = repositoryMeasurement.getThermometerId();
        if (categoryAlert!=null){
            double ecartMeasurement = alert.getEcart();
            view.showAlert(expectedMeasurement, ecartMeasurement, categoryAlert, measurement.typeMeasurement().toString());
            MeasurementAlertDTO measurementAlertDTO = new MeasurementAlertDTO(measurement, configuration.thermometerName(), alert);
            try {
                repositoryMeasurement.saveMeasurementWithAlert(measurementAlertDTO);
            } catch (SQLException e) {
                view.displayOutput(String.valueOf(e));
            }
        } else {
            repositoryMeasurement.saveMeasurement(measurement, configuration.thermometerName());
        }
    }

    @Override
    public void onNext(Measurement measurement, Double expectedMeasurement) {
        presentAverageTemperature(measurement, expectedMeasurement);
    }

    public void runMainLoop() throws IOException {
        try (var input = new BufferedReader(new InputStreamReader(System.in))) {
            boolean quitRequested = false;
            boolean changedProbe = false;

            do {
                view.displayOutput("> ");
                String cmd = input.readLine();
                quitRequested = processCommand(cmd.strip(), changedProbe);

            } while (!quitRequested);
        } catch (IOException e) {
            handleIOException();
        }
    }

    private boolean processCommand(String cmd, boolean changedProbe) {
        switch (cmd) {
            case "h":
                return displayHelp();
            case "q":
                return true;
            case "r":
                return changeTemperature('+', changedProbe);
            case "m":
                return changeTemperature('-', changedProbe);
            case "s":
                return toggleProbe(changedProbe);
            default:
                return handleInvalidCommand();
        }
    }

    private boolean displayHelp() {
        view.displayOutput("h - List the commands");
        view.displayOutput("m - Mitigate the generated temperature");
        view.displayOutput("r - Raise the generated temperature");
        view.displayOutput("q - quit the application");
        return false;
    }

    private boolean changeTemperature(char operation, boolean changedProbe) {
        int probeIndex = changedProbe ? 1 : 0;
        TypeMeasurement measurementType = changedProbe ? TypeMeasurement.HUMIDITY : TypeMeasurement.TEMPERATURE;
        probes.get(probeIndex).changeMeasurement(operation, measurementType);
        return false;
    }

    private boolean toggleProbe(boolean changedProbe) {
        view.displayProbeName(!changedProbe ? "Humidité" : "Température");
        return false;
    }

    private boolean handleInvalidCommand() {
        view.displayOutput("Invalid command. Type 'h' for help.");
        return false;
    }

    private void handleIOException() throws IOException {
        throw new IOException("Error while getting the standard input stream");
    }
}
