package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Aggregator implements Subscriber<Measurement>, Publisher<Measurement> {
    private final List<Subscriber<Measurement>> subscribers = new ArrayList<>();
    final private List<Measurement> measurements = new ArrayList<>();
    private int increment = 0;

    public Aggregator(){}

    @Override
    public void subscribe(Subscriber<Measurement> subscriber) {
        this.subscribers.add(subscriber);
    }

    public void notifySubscribers(Measurement measurement, Alert alert) {
        for (Subscriber<Measurement> s : this.subscribers) {
            s.onNext(measurement, alert);
        }
    }

    /**
     * Ajoute la mesure à la liste des mesures et incrémente le compteur.
     * Si le compteur atteint 20, calcule la moyenne des mesures et l'envoie aux abonnés via onNext du Subscriber.
     * @param measurement : la mesure à ajouter à la liste
     */
    @Override
    public void onNext(Measurement measurement, Alert alert) {
        this.measurements.add(measurement);
        this.increment++;
        int maxMeasurements = 20;
        if (this.increment==maxMeasurements) {
            Measurement averageMeasurement = calculateAverage();

            notifySubscribers(averageMeasurement, alert); //DEBUG----if (averageMeasurement.typeMeasurement().equals("temperature")) {

            resetMeasurement();
        }
    }

    /**
     * Calcule la moyenne des mesures et la retourne.
     * @return la moyenne des mesures
     */
    public Measurement calculateAverage() {
        LocalDateTime firstMeasurement = this.measurements.get(0).dateTime();
        double averageMeasurementDouble = this.measurements.stream().mapToDouble(Measurement::measurementValue).average().orElse(0.0);
        double roundedAverageMeasurement = (new BigDecimal(Double.toString(averageMeasurementDouble)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        String typeMeasurement = this.measurements.get(0).typeMeasurement();
        this.increment = 0;
        return new Measurement(roundedAverageMeasurement, firstMeasurement, this.measurements.get(0).expectedMeasurement(), typeMeasurement);
    }

    public void resetMeasurement() {
        measurements.clear();
    }
}