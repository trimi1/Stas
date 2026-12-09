package stas.thermometer.infrastructures;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public class PropertiesManager {
    /**
     * loadPropertiesFromFile() permet de charger les propriétés du fichier de configuration
     * @return properties : propriétés du fichier de configuration
     */
    public Properties loadPropertiesFromFile(File filePath) throws IOException {
        Properties properties = new Properties();
        try (FileReader fileReader = new FileReader(filePath)) {
            properties.load(fileReader);
        } catch (IOException e) {
            throw new IOException("Dev : readConfig à rencontré un souci : " + e.getMessage());
        }
        return properties;
    }
}
