package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AlertManager implements Subscriber<Measurement>, Publisher<Measurement> {
    private final List<Subscriber<Measurement>> subscribers = new ArrayList<>();
    private static final double GAP_MEASUREMENT_ZERO = 0.0;
    private static final LocalDateTime NULL_DATE_TIME_ZERO = LocalDateTime.of(0, 1, 1, 0, 0, 0);
    private static final int COUNT_REMAINING_AFTER_ALERT = 3;

    private LocalDateTime startAlertDatetime = NULL_DATE_TIME_ZERO;
    private int alertPositiveCount = 0;
    private int alertNegativeCount = 0;
    private int goodMeasurementCount = 0;

    public AlertManager(){
    }


    @Override
    public void subscribe(Subscriber<Measurement> subscriber) {
        this.subscribers.add(subscriber);
    }

    public void notifySubscribers(Measurement item, Alert alert) {
        for (Subscriber<Measurement> s : this.subscribers) {
            s.onNext(item, alert);
        }
    }

    @Override
    public void onNext(Measurement measurement, Alert alert) {
        //Vérifie si la différence de température est supérieur à 10% de la température attendue
        double gapMeasurement = getGapMeasurement(measurement);

        handleMeasurementAndAlert(measurement, gapMeasurement, alert);
    }

    /**
     * Vérifie si la différence de température est supérieur à 10% de la température attendue
     * @return la différence de température si elle est supérieur à 10% de la température attendue, 0 sinon
     */
    private double getGapMeasurement(Measurement measurement) {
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
     * ///////////////////////////////////// Explication du fonctionnement \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\ :
     * 1. On additionne les alertes positives et négatives dans alertCount et on multiplie par 2 alertCount pour obtenir la durée de l'alerte en secondes.
     * 2. Si gapMeasurement est égal à 0 -> pas d'alerte. Celà signifie que l'on rentre dans la règle des 6 secondes avec de bonnes mesures (voir pdf).
     *    2.1. Si alertCount est supérieur à 0, celà signifie qu'il y a eu des alertes précédentes, on incrémente goodMeasurementCount.
     *    2.2. //TODO:AOUT: a finir
     *    2.3.
     *   2.4.
     * 3. Si gapMeasurement est différent de 0, on a une alerte.
     *    3.1. Si startAlertDatetime est null, celà signifie que c'est la première alerte, on initialise startAlertDatetime.
     *    3.2. On incrémente alertPositiveCount si gapMeasurement est positif, alertNegativeCount sinon.
     *    3.3. On crée l'alerte et on notifie les abonnés.
     */
    private void handleMeasurementAndAlert(Measurement averageMeasurement, double gapMeasurement, Alert alert) {
        //System.out.println("|--------------------------------DEBUG-MOD---------------------------|");
        int alertCount = alertPositiveCount + alertNegativeCount;
        int duration = 2 * alertCount;
        //System.out.println("=============DEBUG : alertCount = " + alertCount);
        if (gapMeasurement == GAP_MEASUREMENT_ZERO) {
            if (alertCount > 0) {
            handleGoodMeasurement(averageMeasurement, gapMeasurement, duration);
            } else {
                notifySubscribers(averageMeasurement, alert); // Alert est null dans ce cas
            }
        } else {
            handleBadMeasurement(averageMeasurement, gapMeasurement, duration);
        }
    }

    private void handleGoodMeasurement(Measurement averageMeasurement, double gapMeasurement, int duration) {
        goodMeasurementCount++;
        //System.out.println("=============DEBUG : goodMeasurementCount = " + goodMeasurementCount);
        if (goodMeasurementCount < COUNT_REMAINING_AFTER_ALERT) {
            alertCreation(false, gapMeasurement, duration, averageMeasurement);
            //System.out.println("///===///==///===///DEBUG : Alerte suspendu");
        } else if (goodMeasurementCount == COUNT_REMAINING_AFTER_ALERT) { // Réinitialiser les compteurs et startAlertDatetime si 6 secondes se sont écoulées avec de bonnes mesures
            alertCreation(true, gapMeasurement, duration, averageMeasurement);
            resetAlertCounters();
            //System.out.println("///////////////////DEBUG : Alerte terminée");
        }
    }

    private void handleBadMeasurement(Measurement averageMeasurement, double gapMeasurement, int duration) {
        if (startAlertDatetime.equals(NULL_DATE_TIME_ZERO)) {
            startAlertDatetime = averageMeasurement.dateTime();
        }

        if (gapMeasurement > 0) {
            alertPositiveCount++;
            //System.out.println("=============DEBUG : alertPositiveCount = " + alertPositiveCount);
        } else {
            alertNegativeCount++;
            //System.out.println("=============DEBUG : alertNegativeCount = " + alertNegativeCount);
        }

        alertCreation(false, gapMeasurement, duration, averageMeasurement);
        //System.out.println("/................./DEBUG : Alerte en cours");
    }

    private void resetAlertCounters() {
        goodMeasurementCount = 0;
        alertPositiveCount = 0;
        alertNegativeCount = 0;
        startAlertDatetime = NULL_DATE_TIME_ZERO;
    }

    /**
     * Vérifie si le nombre d'alertes positives est supérieur au nombre d'alertes négatives.
     * @return true si le nombre d'alertes positives est supérieur au nombre d'alertes négatives, false sinon
     */
    private boolean isAlertPositive() {
        return alertPositiveCount > alertNegativeCount;
    }
}
