package stas.thermometer.app;

// Dépendances tierces
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.infrastructures.*;
import stas.thermometer.domains.*;
import stas.thermometer.presentations.*;
import stas.thermometer.views.*;

import java.util.List;
import java.util.Map;
import java.util.Properties;

// Dépendances propres
import java.io.*;
import java.util.concurrent.*;

public class App {
    private static final Logger LOG = LogManager.getLogger("stas");

    public static void main(String[] args) {
        try {
            Properties properties = getProperties(args);
            //**Obtenir propriétés du fichier de configuration -> return object Configuration avec ces propriétés
            readJalons readJalons = new readJalons();
            Map<String, Double> temperatureJalons = readJalons.readJalonsAddToMap(properties , "j");
            Map<String, Double> humidityJalons = readJalons.readJalonsAddToMap(properties, "h");

            Configuration configuration = new Configuration(properties.getProperty("name"),properties.getProperty("dateTimeFormat"),properties.getProperty("temperatureFormat"), properties.getProperty("humidityFormat"), properties.getProperty("path"), properties.getProperty("user"), properties.getProperty("password"));

            //BASE DE DONNEES
            ConnectionDB connectionDB = new ConnectionDB(configuration);
            IRepository repositoryMeasurement = new Repository(connectionDB);

            //insérer le nom du thermomètre dans la base de données
            if (!repositoryMeasurement.isThermometerInDB(configuration.thermometerName())){
                repositoryMeasurement.saveThermometer(configuration.thermometerName());
            }
            /*----*/

            ThermometerPresenter presenter = setupPresenter(configuration, repositoryMeasurement);
            presenter.displayConfigName(configuration.thermometerName());


            Profile profileTemperature = new Profile(temperatureJalons, TypeMeasurement.TEMPERATURE);
            Profile profileHumidity = new Profile(humidityJalons, TypeMeasurement.HUMIDITY);

            Probe probeTemperature = new Probe(profileTemperature);
            Probe probeHumidity = new Probe(profileHumidity);
            Aggregator aggregatorTemperature = new Aggregator();
            Aggregator aggregatorHumidity = new Aggregator();
            subscribeObjects(probeTemperature, probeHumidity, aggregatorTemperature, aggregatorHumidity, presenter);

            ScheduledExecutorService scheduledExecutor = setupThread(probeTemperature, probeHumidity);

            presenter.setProbeToPresenter(List.of(probeTemperature, probeHumidity));
            presenter.runMainLoop();

            scheduledExecutor.shutdown();
            connectionDB.closeConnection();
        } catch (IOException e) {
            LOG.error("IOException :\n"+e.getMessage());
        }
        catch (Exception e) {
            LOG.error("Exception :\n"+e.getMessage());
        }
    }

    private static Properties getProperties(String[] args) throws IOException {
        if (!args[0].startsWith("--config-file")) {
            throw new IllegalArgumentException("/!\\ stas: missing configuration file argument");
        }
        if (args.length < 2) {
            throw new IllegalArgumentException("/!\\ stas: missing second argument for configuration file path");
        }
        String configFilePath = args[1];

        //**Lire le fichier de configuration
        IniConfigurationReader configReader = new IniConfigurationReader(configFilePath);
        return configReader.readConfigProperties();
    }

    /**
     * Créer un object ThermometerPresenter
     * @param configuration : object Configuration
     * @return object ThermometerPresenter
     */
    private static ThermometerPresenter setupPresenter(Configuration configuration, IRepository repositoryMeasurement){
        ThermometerView view = new ConsoleThermometerView();//**Créer la vue initiale
        return new ThermometerPresenter(view, configuration, repositoryMeasurement);
    }

    /**
     * Souscrire les objets
     * @param probeTemperature : object Probe
     * @param probeHumidity : object Probe
     * @param aggregatorTemperature : object Aggregator
     * @param aggregatorHumidity : object Aggregator
     * @param presenter : object ThermometerPresenter
     */
    private static void subscribeObjects(Probe probeTemperature, Probe probeHumidity, Aggregator aggregatorTemperature, Aggregator aggregatorHumidity, ThermometerPresenter presenter){
        probeTemperature.subscribe(aggregatorTemperature);
        probeHumidity.subscribe(aggregatorHumidity);
        aggregatorTemperature.subscribe(presenter);
        aggregatorHumidity.subscribe(presenter);
    }

    private static ScheduledExecutorService setupThread(Probe probeTemperature, Probe probeHumidity) {
        var task = new RefreshProbeTask(probeTemperature, probeHumidity);
        var scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutor.scheduleAtFixedRate(task, 0, 100, TimeUnit.MILLISECONDS);
        return scheduledExecutor;
    }
}
class RefreshProbeTask implements Runnable {
    private final Probe probeTemperature;
    private final Probe probeHumidity;
    public RefreshProbeTask(Probe probeTemperature, Probe probeHumidity) {
        this.probeTemperature = probeTemperature;
        this.probeHumidity = probeHumidity;
    }
    @Override
    public void run() {
        probeTemperature.refresh();
        probeHumidity.refresh();
    }
}
