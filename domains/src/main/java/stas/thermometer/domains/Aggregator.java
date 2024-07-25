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
    private static final double GAP_MEASUREMENT_ZERO = 0.0;
    //TODO OK:AOUT: AJOUTER VARIABLE GLOBAL DE TEMPS (debut de l'alerte) ET CONTEUR POUR L'ALERTE
    private LocalDateTime startAlertDatetime = null;
    private int alertPositiveCount = 0;
    private int alertNegativeCount = 0;
    private int goodMeasurementCount = 0;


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
            double gapMeasurement = getGapMeasurement(averageMeasurement);

            if (averageMeasurement.typeMeasurement().equals("temperature")) {//TODO :AOUT:DEBUG A RETIRER
                handleMeasurementAndAlert(averageMeasurement, gapMeasurement, alert);
            }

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
        //double gapMeasurement = getGapMeasurement(averageMeasurement); ---> pr calculer le gap
    }

    /**
     * Vérifie si la différence de température est supérieur à 10% de la température attendue
     * @return la différence de température si elle est supérieur à 10% de la température attendue, 0 sinon
     */
    public double getGapMeasurement(Measurement measurement) {
        double gapMeasurement = measurement.measurementValue() - measurement.expectedMeasurement();
        gapMeasurement = (BigDecimal.valueOf(gapMeasurement).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        if (!(Math.abs(gapMeasurement) > (0.1 * measurement.expectedMeasurement()))) {
            gapMeasurement = 0;
        }
        return gapMeasurement;
    }

    /**
     * Crée une alerte et l'envoie aux abonnés.
     * @param isFinishedAlert : true si l'alerte est terminée, false sinon
     * @param gapMeasurement : la différence de température
     * @param duration : la durée de l'alerte
     * @param averageMeasurement : la moyenne des mesures
     */
    private void alertCreation(boolean isFinishedAlert, double gapMeasurement, int duration, Measurement averageMeasurement) {
        LocalDateTime endAlertDatetime = startAlertDatetime.plusSeconds(duration);
        LocalDateTime[] dateTimesAlert = {startAlertDatetime, averageMeasurement.dateTime(), endAlertDatetime};
        Alert alert = new Alert(gapMeasurement, isAlertPositive(), isFinishedAlert, duration, dateTimesAlert);
        notifySubscribers(averageMeasurement, alert);
    }

    /**
     * Gère les mesures et les alertes.
     * @param averageMeasurement : la moyenne des mesures
     * @param gapMeasurement : la différence de température
     * @param alert : l'alerte
     * Explication du fonctionnement :
     * 1. On additionne les alertes positives et négatives dans alertCount et on multiplie par 2 alertCount pour obtenir la durée de l'alerte en secondes.
     * 2. Si gapMeasurement est égal à 0, celà signifie qu'il n'y a pas de différence de température/humidité par rapport à celle attendue.
     *    2.1. on est donc face à une bonne mesure, on incrémente goodMeasurementCount.
     *    2.2. Si goodMeasurementCount est égal à 2 et qu'il y a eu des alertes, celà signifie que l'alerte n'est pas terminée. (2 bonne mesures X 2 secondes = 4 secondes)
     *    2.3. Si goodMeasurementCount est égal à 3 et qu'il y a eu des alertes, celà signifie que l'alerte est terminée. (3 bonne mesures X 2 secondes = 6 secondes)
     *    ---> On réinitialise les compteurs et startAlertDatetime.
     *   2.4. On notifie les abonnés avec la moyenne des mesures et null pour l'alerte.
     * 3. Si gapMeasurement est différent de 0, celà signifie qu'il y a une différence de température/humidité par rapport à celle attendue.
     *    3.1. Si startAlertDatetime est null, celà signifie que c'est la première alerte, on initialise startAlertDatetime.
     *    3.2. On incrémente alertPositiveCount si gapMeasurement est positif, alertNegativeCount sinon.
     *    3.3. On crée l'alerte et on notifie les abonnés.
     */
    private void handleMeasurementAndAlert(Measurement averageMeasurement, double gapMeasurement, Alert alert) {
        System.out.println("|-------------------------------------------------------------------|");
        int alertCount = alertPositiveCount + alertNegativeCount;
        int duration = 2 * alertCount;

        System.out.println("-----------DEBUG : alertCount = " + alertCount);
        if (gapMeasurement == GAP_MEASUREMENT_ZERO) {
            if (alertCount > 0) {
                goodMeasurementCount++;
            }

            System.out.println("-----------DEBUG : goodMeasurementCount = " + goodMeasurementCount);
            if (goodMeasurementCount <= 2 && alertCount > 0) {
                alertCreation(false, gapMeasurement, duration, averageMeasurement);
                System.out.println("///---///--///---///DEBUG : Alerte suspendu");
            } else if (goodMeasurementCount == 3 && alertCount > 0) {// Réinitialiser les compteurs et startAlertDatetime si 6 secondes se sont écoulées avec de bonnes mesures
                alertCreation(true, gapMeasurement, duration, averageMeasurement);

                goodMeasurementCount = 0;
                alertPositiveCount = 0;
                alertNegativeCount = 0;
                startAlertDatetime = null;

                System.out.println("///////////////////DEBUG : Alerte terminée");
            }
            notifySubscribers(averageMeasurement, alert); // Alert est null dans ce cas
        } else {
            if (startAlertDatetime == null) {
                startAlertDatetime = averageMeasurement.dateTime();
            }

            if (gapMeasurement > 0) {
                alertPositiveCount++;
                System.out.println("-----------DEBUG : alertPositiveCount = " + alertPositiveCount);

            } else {
                alertNegativeCount++;
                System.out.println("-----------DEBUG : alertNegativeCount = " + alertNegativeCount);
            }

            alertCreation(false, gapMeasurement, duration, averageMeasurement);
            System.out.println("/................./DEBUG : Alerte en cours");
        }
    }

    /**
     * Vérifie si le nombre d'alertes positives est supérieur au nombre d'alertes négatives.
     * @return true si le nombre d'alertes positives est supérieur au nombre d'alertes négatives, false sinon
     */
    private boolean isAlertPositive() {
        return alertPositiveCount > alertNegativeCount;
    }

    public void resetMeasurement() {
        measurements.clear();
    }
}