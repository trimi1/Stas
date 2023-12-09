package stas.thermometer.presentations;

import stas.thermometer.domains.*;
import stas.thermometer.domains.persoExceptions.UnableToInsertDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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

    public void presentAverageMeasurement(Measurement measurement, double expectedMeasurement) {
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
            saveMeasurement(measurementAlertDTO, null);
        } else {
            saveMeasurement(null, measurement);
        }
    }

    private void saveMeasurement(MeasurementAlertDTO measurementAlertDTO, Measurement measurement) {
        try {
            if (measurementAlertDTO != null) {
                repositoryMeasurement.saveMeasurementWithAlert(measurementAlertDTO);
            } else {
                repositoryMeasurement.saveMeasurement(measurement, configuration.thermometerName());
            }
        } catch (UnableToInsertDataException e) {
            view.displayOutput(e.getMessage());
        }
    }

    @Override
    public void onNext(Measurement measurement, Double expectedMeasurement) {
        presentAverageMeasurement(measurement, expectedMeasurement);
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
        boolean thisChangedProbe = changedProbe;
        switch (cmd) {
            case "s":
                thisChangedProbe = !thisChangedProbe;
                view.displayProbeName(thisChangedProbe ? "Humidité" : "Température");
                return false;
            case "h":
                return displayHelp();
            case "q":
                return true;
            case "r":
                return changeProbeMeasurement('+', thisChangedProbe);
            case "m":
                return changeProbeMeasurement('-', thisChangedProbe);
        }
        return false;
    }

    private boolean displayHelp() {
        view.displayOutput("h - List the commands");
        view.displayOutput("m - Mitigate the generated temperature");
        view.displayOutput("r - Raise the generated temperature");
        view.displayOutput("q - quit the application");
        return false;
    }

    private boolean changeProbeMeasurement(char operation, boolean changedProbe) {
        if (!changedProbe) {
            this.probes.get(0).changeMeasurement(operation, TypeMeasurement.TEMPERATURE);
        } else {
            this.probes.get(1).changeMeasurement(operation, TypeMeasurement.HUMIDITY);
        }
        return false;
    }

    private void handleIOException() throws IOException {
        throw new IOException("Error while getting the standard input stream");
    }
}
