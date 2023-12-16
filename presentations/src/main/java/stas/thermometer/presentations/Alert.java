package stas.thermometer.presentations;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Alert {
    private final double expectedMeasurement;
    private final double ecartMeasurement;
    private final String[] alertsString;

    public Alert(double averageMeasurement, double expectedMeasurement, String[] alertsString) {
        this.expectedMeasurement = expectedMeasurement;
        this.ecartMeasurement = averageMeasurement - expectedMeasurement;
        this.alertsString = alertsString.clone();
    }

    /**
     * Vérifie si la différence de température est supérieur à 10% de la température attendue
     * @return la catégorie de l'alerte
     */
    public String checkAlert() {
        String category = null;
        if (Math.abs(ecartMeasurement) >= 0.1 * expectedMeasurement) {
            category = (ecartMeasurement > 0) ? alertsString[1] : alertsString[0];
        }
        return category;
    }

    public double getEcart() {
        return (BigDecimal.valueOf(Math.abs(ecartMeasurement)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
    }

    public double getExpectedMeasurement() {
        return expectedMeasurement;
    }
}
