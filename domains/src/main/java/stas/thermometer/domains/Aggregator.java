package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Aggregator implements Subscriber<Measurement, Double>, Publisher {
    final private List<Subscriber> aggregatorSubscribers = new ArrayList<>();
    final private List<Measurement> measurements = new ArrayList<>();
    private int increment = 0;

    public Aggregator(){}

    @Override
    public void subscribe(Subscriber subscriber) {
        this.aggregatorSubscribers.add(subscriber);
    }

    /**
     * Ajoute la mesure à la liste des mesures et incrémente le compteur.
     * Si le compteur atteint 20, calcule la moyenne des mesures et l'envoie aux abonnés via onNext du Subscriber.
     * @param measurement : la mesure
     * @param expectedMeasurement : la température attendue
     */
    @Override
    public void onNext(Measurement measurement, Double expectedMeasurement) {
        this.measurements.add(measurement);
        this.increment++;
        int maxMeasurements = 20;
        if (this.increment==maxMeasurements) {
            this.aggregatorSubscribers.forEach(subscriber -> subscriber.onNext(calculateAverage(), expectedMeasurement));
            resetMeasurement();
        }
    }

    /**
     * Calcul la moyenne des mesures
     * @return la moyenne des mesures
     */
    public Measurement calculateAverage() {
        LocalDateTime firstMeasurement = this.measurements.get(0).dateTime();
        double averageMeasurementDouble = this.measurements.stream().mapToDouble(Measurement::temperature).average().orElse(0.0);
        TypeMeasurement typeMeasurement = this.measurements.get(0).typeMeasurement();

        //BigDecimal roundedValue = new BigDecimal(averageMeasurementDouble).setScale(2, RoundingMode.HALF_UP);
        BigDecimal roundedValue = new BigDecimal(Double.toString(averageMeasurementDouble)).setScale(2, RoundingMode.HALF_UP);
        double roundedAverageMeasurement = roundedValue.doubleValue();

        Measurement averageMeasurement = new Measurement(roundedAverageMeasurement, firstMeasurement, typeMeasurement);
        this.increment = 0;
        return averageMeasurement;
    }

    private void resetMeasurement() {
        measurements.clear();
    }
}