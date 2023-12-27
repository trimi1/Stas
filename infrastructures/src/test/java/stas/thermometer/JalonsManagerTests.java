package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.infrastructures.JalonsManager;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class JalonsManagerTests {
    //|||||||||\\**--**--**--HAPPY PATH--**--**--**//|||||||||\\
    //-*-*-*-*TESTES readJalonsAddToList()*-*-*-*\\
    // testé si readJalonsAddToList() lit les jalons et les ajoute aux listes respectives avec les données correctes
    @Test
    public void ShouldReadJalonsAddToList_When_PropertiesAreCorrect() {
        // Arrange
        JalonsManager jalonsManager = new JalonsManager();

        Properties properties = new Properties();

        properties.setProperty("path", "jdbc:mysql://test:/test");
        properties.setProperty("user", "A100000");
        properties.setProperty("password", "0000");
        properties.setProperty("name", "Test Room One");
        properties.setProperty("temperatureFormat", "0.00°");
        properties.setProperty("humidityFormat", "0%");
        properties.setProperty("dateTimeFormat", "dd/MM/YYYY à HH:mm:ss");
        properties.setProperty("j00", "20");
        properties.setProperty("j01", "21");
        properties.setProperty("j02", "22");
        properties.setProperty("j03", "23");
        properties.setProperty("h00", "0.2");
        properties.setProperty("h01", "0.3");
        properties.setProperty("h02", "0.4");
        properties.setProperty("h03", "0.5");

        String keyStartsWithJ = "j";
        String keyStartsWithH = "h";

        // Act
        List<Double> jalonsJ = jalonsManager.readJalonsAddToList(properties, keyStartsWithJ);
        List<Double> jalonsH = jalonsManager.readJalonsAddToList(properties, keyStartsWithH);

        // Assert
        assertAll(
                () -> assertEquals(20, jalonsJ.get(0)),
                () -> assertEquals(21, jalonsJ.get(1)),
                () -> assertEquals(22, jalonsJ.get(2)),
                () -> assertEquals(23, jalonsJ.get(3)),
                () -> assertEquals(0.2, jalonsH.get(0)),
                () -> assertEquals(0.3, jalonsH.get(1)),
                () -> assertEquals(0.4, jalonsH.get(2)),
                () -> assertEquals(0.5, jalonsH.get(3))
        );
    }
}
