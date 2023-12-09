package stas.thermometer.infrastructures;

import stas.thermometer.domains.ConfigurationReader;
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
    public Properties readConfigProperties() throws IOException {
        if (!this.filePath.exists()) {
            throw new IOException("/!\\ stas: configuration file not found");
        }

        propertiesManip propertiesManip = new propertiesManip();
        Properties properties = propertiesManip.loadPropertiesFromFile(this.filePath);

        checkerProperties checkerProperties = new checkerProperties();
        checkerProperties.checkRequiredProperties(properties);
        return properties;
    }
}