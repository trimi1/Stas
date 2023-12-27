package stas.thermometer.infrastructures;

import java.util.*;

public class JalonsManager {
    /**
     * Lit les propriétés et ajoute les jalons dans une liste
     * @param properties : propriétés à lire
     * @param keyStartsWith : clé de début de jalon
     * @return : liste des jalons
     */
    public List<Double> readJalonsAddToList(Properties properties, String keyStartsWith) {
        List<Double> jalons = new ArrayList<>();
        List<String> keys = new ArrayList<>(properties.stringPropertyNames());
        Collections.sort(keys);
        for (String key : keys) {
            if (key.length()==3&&(key.substring(0, 1).equals(keyStartsWith))) {
                double temperature = Double.parseDouble(properties.getProperty(key));
                jalons.add(temperature);
            }
        }
        return jalons;
    }

}
