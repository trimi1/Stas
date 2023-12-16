package stas.thermometer.infrastructures;

import stas.thermometer.domains.perso.exceptions.MissingPropertyException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class checkerProperties {
    public void checkRequiredProperties(Properties properties) throws MissingPropertyException {
        List<String> missingProperties = new ArrayList<>();
        List<String> requiredProperties = List.of("name", "temperatureFormat", "humidityFormat", "dateTimeFormat");

        for (String property : requiredProperties) {
            if (!properties.containsKey(property)) {
                missingProperties.add("UTILISATEUR : stas: missing required property " + property);
            }
        }

        if (!missingProperties.isEmpty()) {
            throw new MissingPropertyException(String.join("\n", missingProperties));
        }
    }
}