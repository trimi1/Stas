package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Alert {
    private final double expectedMeasurement;
    private final double ecartMeasurement;
    private final TypeMeasurement typeMeasurement;

    public Alert(double averageMeasurement, double expectedMeasurement, TypeMeasurement typeMeasurement) {
        this.typeMeasurement = typeMeasurement;
        this.expectedMeasurement = expectedMeasurement;
        this.ecartMeasurement = averageMeasurement - expectedMeasurement;
    }

    /**
     * Vérifie si la différence de température est supérieur à 10% de la température attendue
     * @return la catégorie de l'alerte
     */
    public String checkAlert(){
        String category = null;
        if (Math.abs(ecartMeasurement) >= 0.1 * expectedMeasurement) {
            if (typeMeasurement == TypeMeasurement.TEMPERATURE){
                category = (ecartMeasurement > 0) ? "Surchauffe" : "Refroidissement";
            } else {
                category = (ecartMeasurement > 0) ? "Trop Humide" : "Trop Sec";
            }

        }
        return category;
    }

    public double getEcart() {
        BigDecimal roundedValue = BigDecimal.valueOf(Math.abs(ecartMeasurement)).setScale(2, RoundingMode.HALF_UP);
        return roundedValue.doubleValue();
    }

    public double getExpectedMeasurement() {
        return expectedMeasurement;
    }
}
