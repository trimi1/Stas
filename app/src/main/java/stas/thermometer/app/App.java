package stas.thermometer.app;

// Dépendances tierces
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.domains.my_exceptions.*;
import stas.thermometer.infrastructures.*;
import stas.thermometer.domains.*;
import stas.thermometer.presentations.*;
import stas.thermometer.views.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

// Dépendances propres
import java.io.*;
import java.util.concurrent.*;

public class App {
    private static final Logger LOG = LogManager.getLogger("stas");

    public static void main(String[] args) {
        ThermometerView view = new ConsoleThermometerView();//**Créer ConsoleThermometerView
        try {
            Properties properties = getProperties(args);//**Lire le fichier de configuration

            Configuration configuration = setupConfiguration(properties);//**Créer Configuration sur base des propriétés

            ThermometerData temperatureData = setupThermometerData(properties)[0];//**Créer les données des probes
            ThermometerData humidityData = setupThermometerData(properties)[1];

            ConnectionDB connectionDB = new ConnectionDB(configuration);//**Connection BD
            IRepository repository = new Repository(connectionDB, configuration.thermometerName());//**Créer Repository

            Probe probeTemperature = new Probe(temperatureData);
            Probe probeHumidity = new Probe(humidityData);
            Aggregator aggregatorTemperature = new Aggregator();
            Aggregator aggregatorHumidity = new Aggregator();
            AlertManager alertManagerTemperature = new AlertManager();
            AlertManager alertManagerHumidity = new AlertManager();

            Formater formater = new Formater();//**Créer Formater (pr formatter les données)
            ThermometerPresenter presenter = new ThermometerPresenter(view, formater, repository, List.of(probeTemperature, probeHumidity));
            subscribeObjects(probeTemperature, probeHumidity, aggregatorTemperature, aggregatorHumidity, alertManagerTemperature, alertManagerHumidity, presenter);//**Pattern Observer : Souscrire les objets

            ScheduledExecutorService scheduledExecutor = setupThread(probeTemperature, probeHumidity, repository, LOG);//**Rafraichir les sondes toutes les 100ms

            presenter.displayAndSaveThermometer();//**Afficher le nom du thermomètre et le sauvegarder dans la BD
            presenter.runMainLoop();//**Lancer le menu

            scheduledExecutor.shutdown();//**Arrêter le thread
            connectionDB.closeConnection();//**Fermer la connection à la BD
        }
        catch (WrongConnectionException | ConfigurationFileNotFoundException | MissingPropertyException |
               MissingConfigFileArgumentException | MissingConfigFilePathArgumentException e) {
            view.displayOutput(e.getMessage());
        }
        catch (IOException e) {
            LOG.error("IOException :\n"+e.getMessage());
        }
        catch (Exception e) {
           LOG.error("Exception :\n"+e.getMessage());
        }
    }

    private static Configuration setupConfiguration(Properties properties) throws MissingPropertyException {
        return new Configuration(
                properties.getProperty("name"),
                properties.getProperty("path"),
                properties.getProperty("user"),
                properties.getProperty("password"));
    }

    private static ThermometerData[] setupThermometerData(Properties properties) throws MissingPropertyException {
        ThermometerData[] thermometerData = new ThermometerData[2];

        JalonsManager jalonsManager = new JalonsManager();//**Lire les jalons et les ajouter aux listes respectives
        List<Double> temperatureJalons = jalonsManager.readJalonsAddToList(properties , "j");
        List<Double> humidityJalons = jalonsManager.readJalonsAddToList(properties, "h");

        String[] temperatureFormats = {properties.getProperty("dateTimeFormat"), properties.getProperty("temperatureFormat")};
        String[] humidityFormats = {properties.getProperty("dateTimeFormat"), properties.getProperty("humidityFormat")};

        ThermometerData temperatureData = new ThermometerData(
                "temperature",
                temperatureJalons,
                temperatureFormats,
                new double[] {0.5, 0.5},
                new String[] {"Refroidissement", "Surchauffe"});//**Initialiser les données de la sonde de température
        ThermometerData humidityData = new ThermometerData(
                "humidite",
                humidityJalons,
                humidityFormats,
                new double[] {0.04, 0.05},
                new String[] {"Trop sec", "Trop humide"});//**Initialiser les données de la sonde d'humidité

        thermometerData[0] = temperatureData;
        thermometerData[1] = humidityData;
        return thermometerData;
    }

    private static Properties getProperties(String[] args) throws IOException, MissingPropertyException, ConfigurationFileNotFoundException, MissingConfigFileArgumentException, MissingConfigFilePathArgumentException {
        if (!args[0].startsWith("--config-file")) {
            throw new MissingConfigFileArgumentException();
        }
        if (args.length < 2) {
            throw new MissingConfigFilePathArgumentException();
        }
        String configFilePath = args[1];

        IniConfigurationReader configReader = new IniConfigurationReader(configFilePath);
        return configReader.readConfigProperties();//**Lire le fichier de configuration
    }

    private static void subscribeObjects(Probe probeTemperature, Probe probeHumidity, Aggregator aggregatorTemperature, Aggregator aggregatorHumidity, AlertManager alertManagerTemperature, AlertManager alertManagerHumidity, ThermometerPresenter presenter) {
        probeTemperature.subscribe(aggregatorTemperature);
        probeHumidity.subscribe(aggregatorHumidity);
        aggregatorTemperature.subscribe(alertManagerTemperature);
        aggregatorHumidity.subscribe(alertManagerHumidity);
        alertManagerTemperature.subscribe(presenter);
        alertManagerHumidity.subscribe(presenter);
    }

    private static ScheduledExecutorService setupThread(Probe probeTemperature, Probe probeHumidity, IRepository repository, Logger LOG) {
        var task = new RefreshProbeTask(probeTemperature, probeHumidity, repository, LOG);
        var scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutor.scheduleAtFixedRate(task, 0, 100, TimeUnit.MILLISECONDS);
        return scheduledExecutor;
    }
}
class RefreshProbeTask implements Runnable {
    private final Probe probeTemperature;
    private final Probe probeHumidity;
    private final IRepository repository;
    private final Logger LOG;

    public RefreshProbeTask(Probe probeTemperature, Probe probeHumidity, IRepository repository, Logger LOG) {
        this.probeTemperature = probeTemperature;
        this.probeHumidity = probeHumidity;
        this.repository = repository;
        this.LOG = LOG;
    }

    private void executeMeasurementChangeCommand(){
        try{
            MeasurementChangeCommand command = repository.getLatestMeasurementChangeCommand();
            if (command != null) {
                if (command.ProbeType().equals("temperature")) {
                    probeTemperature.changeMeasurement(command.IsIncrease() ? '+' : '-');
                } else {
                    probeHumidity.changeMeasurement(command.IsIncrease() ? '+' : '-');
                }
                repository.deleteLatestMeasurementChangeCommand();
            }
        } catch (UnableToReadDataException | UnableToDeleteDataException e) {
            LOG.error("UTILISATEUR : Error while executing MeasurementChangeCommand :\n"+e.getMessage());
        }
    }

    @Override
    public void run() {
        probeTemperature.refresh();
        probeHumidity.refresh();
        executeMeasurementChangeCommand();
    }
}