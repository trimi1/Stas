package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.my_exceptions.ConfigurationFileNotFoundException;
import stas.thermometer.domains.my_exceptions.MissingPropertyException;
import stas.thermometer.infrastructures.*;

import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class IniConfigurationReaderTests {
    //|||||||||\\**--**--**--HAPPY PATH--**--**--**//|||||||||\\
    //-*-*-*-*TESTES readConfigProperties()*-*-*-*\\
    // testé si readConfigProperties() lit le fichier de configuration et retourne les propriétés correctes
    @Test
    public void ShouldReadConfigFile_When_FileExists() throws MissingPropertyException, IOException, ConfigurationFileNotFoundException {
        // Arrange
        IniConfigurationReader configReader = new IniConfigurationReader("src/test/resources/config.ini");
        // Act
        Properties properties = configReader.readConfigProperties();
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
    // testé si readConfigProperties() retourne ConfigurationFileNotFoundException quand le fichier de configuration n'existe pas
    @Test
    public void ShouldThrowConfigurationFileNotFoundException_When_FileDoesNotExist() {
        // Arrange
        IniConfigurationReader configReader = new IniConfigurationReader("src/test/resources/inexistentFile.ini");
        // Act
        // Assert
        //
        assertThrows(ConfigurationFileNotFoundException.class, configReader::readConfigProperties);
    }

    // testé si readConfigProperties() (plutôt checkRequiredProperties() ) retourne MissingPropertyException quand le fichier de configuration ne contient pas les propriétés requises
    @Test
    public void ShouldThrowMissingPropertyException_When_FileDoesNotContainRequiredProperties() {
        // Arrange
        IniConfigurationReader configReader = new IniConfigurationReader("src/test/resources/configBousille.ini");

        String expectedMessage = "UTILISATEUR : stas: missing required property name\n" +
                "UTILISATEUR : stas: missing required property humidityFormat\n" +
                "UTILISATEUR : stas: missing required property dateTimeFormat";
        // Act
        MissingPropertyException exception = assertThrows(MissingPropertyException.class, configReader::readConfigProperties);
        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }
}
