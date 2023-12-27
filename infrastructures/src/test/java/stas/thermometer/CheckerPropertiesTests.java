package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.my_exceptions.MissingPropertyException;
import stas.thermometer.infrastructures.CheckerProperties;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheckerPropertiesTests {
    //|||||||||\\**--**--**--CAS DÉGRADÉS--**--**--**//|||||||||\\
    // testé si checkRequiredProperties() retourne MissingPropertyException quand le fichier de configuration ne contient pas les propriétés requises
    @Test
public void ShouldThrowMissingPropertyException_When_FileDoesNotContainRequiredProperties() throws MissingPropertyException {
        // Arrange
        Properties properties = new Properties();
        properties.setProperty("path", "jdbc:mysql://testets");
        properties.setProperty("user", "E200231");
        properties.setProperty("password", "0231");
        properties.setProperty("dateTimeFormat", "dd/MM/YYYY à HH:mm:ss");
        properties.setProperty("j00", "20");
        properties.setProperty("h00", "0.5");

        CheckerProperties checkerProperties = new CheckerProperties();

        String expectedMessage = "UTILISATEUR : stas: missing required property name\n" +
                "UTILISATEUR : stas: missing required property temperatureFormat\n" +
                "UTILISATEUR : stas: missing required property humidityFormat";
        // Act
        MissingPropertyException exception = assertThrows(MissingPropertyException.class, () -> checkerProperties.checkRequiredProperties(properties));
        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

}
