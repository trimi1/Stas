package stas.thermometer.views;

import stas.thermometer.presentations.ThermometerView;

import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

public class ConsoleThermometerView implements ThermometerView {

    public ConsoleThermometerView() {
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8.name()));
        } catch (UnsupportedEncodingException e) {
            System.out.println("Dev : UTF-8" + e.getMessage());
        }
    }

    @Override
    public void displayConfigName(String configName){
        System.out.printf("\n|||||\n***** Le nom du thermomètre est %s\n|||||\n", configName);
    }

    @Override
    public void displayAverageTemperature(String firstMeasurementDate, String averageTemperatureString) {
        System.out.printf("|-------------------------------------------------------------------|\n%.23s |--| La température moyenne est de %s\n", firstMeasurementDate , averageTemperatureString);
    }

    @Override
    public void displayAverageHumidity(String firstMeasurementDate, String averageHumidityString) {
        System.out.printf("\n%.23s |--| Le taux d'humidité moyen est de %s\n", firstMeasurementDate , averageHumidityString);
    }

    @Override
    public void showAlert(String expectedMeasurement, String ecartMeasurement, String category, String typeMeasurement) {
        if (typeMeasurement.equals("TEMPERATURE"))
            System.out.printf("ALERTE : %s   |--| T° ecart : %s |--| T° attendue : %s\n", category, ecartMeasurement, expectedMeasurement);
        else if (typeMeasurement.equals("HUMIDITY")) {
            System.out.printf("ALERTE : %s  |--| H(%%) ecart : %s |--| H(%%) attendue : %s\n", category, ecartMeasurement, expectedMeasurement);
        }
    }

    @Override
    public void displayOutput(String output) {
        System.out.println(output);
    }

    @Override
    public void displayProbeName(String probeName) {
        System.out.printf("SONDE %s RELATIVE SÉLECTIONNEE\n", probeName);
    }
}
