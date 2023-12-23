package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
//Aggregator peut herité de abstractProbePublisher (à renommer)
public class Aggregator extends AbstractPublisher<MeasurementAndAlert> implements Subscriber<Measurement> {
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
     * @param measurement : la mesure à ajouter à la liste
     */
    @Override
    public void onNext(Measurement measurement) {
        this.measurements.add(measurement);
        this.increment++;
        int maxMeasurements = 20;
        if (this.increment==maxMeasurements) {
            this.aggregatorSubscribers.forEach(subscriber -> subscriber.onNext(calculateAverage()));
            resetMeasurement();
        }
    }

    /**
     * Calcule la moyenne des mesures et la retourne.
     * @return la moyenne des mesures
     */
    public MeasurementAndAlert calculateAverage() {
        LocalDateTime firstMeasurement = this.measurements.get(0).dateTime();
        double averageMeasurementDouble = this.measurements.stream().mapToDouble(Measurement::measurementValue).average().orElse(0.0);
        double roundedAverageMeasurement = (new BigDecimal(Double.toString(averageMeasurementDouble)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        String typeMeasurement = this.measurements.get(0).typeMeasurement();
        Measurement averageMeasurement = new Measurement(roundedAverageMeasurement, firstMeasurement, this.measurements.get(0).expectedMeasurement(), typeMeasurement);

        this.increment = 0;
        return new MeasurementAndAlert(averageMeasurement, getGapMeasurement(averageMeasurement));
    }

    /**
     * Vérifie si la différence de température est supérieur à 10% de la température attendue
     * @return la différence de température si elle est supérieur à 10% de la température attendue, 0 sinon
     */
    public double getGapMeasurement(Measurement measurement) {
        double gapMeasurement = measurement.measurementValue() - measurement.expectedMeasurement();//gapMeasurement = (BigDecimal.valueOf(Math.abs(gapMeasurement)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        if (!(Math.abs(gapMeasurement) > (0.1 * measurement.expectedMeasurement()))) {
            gapMeasurement = 0;
        }
        return gapMeasurement;
    }

    private void resetMeasurement() {
        measurements.clear();
    }
}