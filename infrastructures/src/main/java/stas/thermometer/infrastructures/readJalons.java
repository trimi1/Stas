package stas.thermometer.infrastructures;

import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

public class readJalons {
    /**
     * readJalons() permet de lire les jalons du fichier de configuration
     * @param properties : propriétés du fichier de configuration
     * @return jalons : jalons du fichier de configuration
     */
    public Map<String, Double> readJalonsAddToMap(Properties properties, String keyStartsWith) {
        Map<String, Double> jalons = new TreeMap<>();
        for (String key : properties.stringPropertyNames()) {
            if (key.length()==3&&(key.substring(0, 1).equals(keyStartsWith))) {
                double temperature = Double.parseDouble(properties.getProperty(key));//*("h".equals(keyStartsWith) ? 100 : 1);
                jalons.put(key, temperature);
            }
        }
        return jalons;
    }
}
