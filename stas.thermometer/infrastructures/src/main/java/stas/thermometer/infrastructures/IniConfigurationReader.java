package stas.thermometer.infrastructures;

import stas.thermometer.domains.ConfigurationReader;
import stas.thermometer.domains.my_exceptions.*;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class IniConfigurationReader implements ConfigurationReader {
    private final File filePath;

    public IniConfigurationReader(String configFilePath) {
        this.filePath =  new File(configFilePath);
    }

    /**
     * Permet de lire le fichier de configuration
     * @return properties : propriétés du fichier de configuration
     */
    @Override
    public Properties readConfigProperties() throws IOException, ConfigurationFileNotFoundException, MissingPropertyException {
        if (!this.filePath.exists()) {
            throw new ConfigurationFileNotFoundException();
        }

        PropertiesManager propertiesManager = new PropertiesManager();
        Properties properties = propertiesManager.loadPropertiesFromFile(this.filePath);

        CheckerProperties checkerProperties = new CheckerProperties();
        checkerProperties.checkRequiredProperties(properties);
        return properties;
    }
}