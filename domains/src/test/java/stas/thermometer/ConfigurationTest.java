package stas.thermometer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import stas.thermometer.domains.*;


public class ConfigurationTest {
    @Test
    public void testCreateConfiguration() {
        Configuration configuration = new Configuration("thermometerName", "dateTimeFormat", "temperatureFormat", "humidityFormat", "urlDB", "userDB", "passwordDB");
        assertNotNull(configuration);
    }
}
