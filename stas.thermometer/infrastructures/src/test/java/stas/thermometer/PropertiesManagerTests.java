package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.infrastructures.PropertiesManager;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class PropertiesManagerTests {
    //|||||||||\\**--**--**--HAPPY PATH--**--**--**//|||||||||\\
    //-*-*-*-*TESTES loadPropertiesFromFile()*-*-*-*\\
    // testé si loadPropertiesFromFile() lit le fichier de configuration et retourne les propriétés correctes
    @Test
    public void ShouldLoadPropertiesFromFile_When_FileExists() throws IOException {
        // Arrange
        PropertiesManager propertiesManager = new PropertiesManager();
        // Act
        File filePath = new File("src/test/resources/config.ini");
        Properties properties = propertiesManager.loadPropertiesFromFile(filePath);
        // Assert
        assertAll(
                () -> assertEquals("Test Room One", properties.getProperty("name")),
                () -> assertEquals("jdbc:mysql://test:/test", properties.getProperty("path")),
                () -> assertEquals("A100000", properties.getProperty("user")),
                () -> assertEquals("0000", properties.getProperty("password")),
                () -> assertEquals("0.00°", properties.getProperty("temperatureFormat")),
                () -> assertEquals("0%", properties.getProperty("humidityFormat")),
                () -> assertEquals("dd/MM/YYYY à HH:mm:ss", properties.getProperty("dateTimeFormat")),
                () -> assertEquals("20", properties.getProperty("j00")),
                () -> assertEquals("0.5", properties.getProperty("h00"))
        );
    }

    //|||||||||\\**--**--**--CAS DÉGRADÉS--**--**--**//|||||||||\\
    // testé si loadPropertiesFromFile() retourne IOException quand le fichier de configuration n'existe pas
    @Test
    public void ShouldThrowIOException_When_FileDoesNotExist() {
        // Arrange
        PropertiesManager propertiesManager = new PropertiesManager();
        // Act
        File filePath = new File("src/test/resources/inexistentFile.ini");
        // Assert
        assertThrows(IOException.class, () -> propertiesManager.loadPropertiesFromFile(filePath));
    }
}
