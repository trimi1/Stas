package stas.thermometer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import stas.thermometer.domains.*;


public class ConfigurationTests {
    @Test
    public void testCreateConfiguration() {
        Configuration configuration = new Configuration("thermometerName", "pathBD", "userDB", "passwordDB");
        assertNotNull(configuration);
        assertAll("configuration",
                () -> assertEquals("thermometerName", configuration.thermometerName()),
                () -> assertEquals("pathBD", configuration.pathBD()),
                () -> assertEquals("userDB", configuration.userDB()),
                () -> assertEquals("passwordDB", configuration.passwordDB())
        );
    }
}
