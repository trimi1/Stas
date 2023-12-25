package stas.thermometer.domains;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class ComputeMeasurement {
    private final ThermometerData thermometerData;
    public ComputeMeasurement(ThermometerData thermometerData) {
        this.thermometerData = thermometerData;
    }
    /**
     * @param timeNow : heure actuelle
     * @return : une mesure aléatoire
     */
    public double computeRandomMeasurement(LocalDateTime timeNow) {
        double error; Random random = new Random();
        error = (random.nextDouble() - 0.5) * 2 * thermometerData.getErrorValue();
        return computeExpectedMeasurement(timeNow) + error;
    }
    /**
     * @param t : heure actuelle
     * @return : une mesure attendue à l'heure actuelle (t) en fonction des jalons
     */
    public double computeExpectedMeasurement(LocalDateTime t) {
        List<Double> jalons = thermometerData.jalons();
        int N = jalons.size();
        double intervalle = 24.0 / N;
        double heureActuelle = t.getHour() + t.getMinute() / 60.0 + t.getSecond() / 3600.0;
        int indiceJalon = (int) Math.floor(heureActuelle / intervalle);
        double jalonDebut = jalons.get(indiceJalon % N);
        double jalonFin = jalons.get((indiceJalon + 1) % N);
        double positionRelative = (heureActuelle % intervalle) / intervalle;
        double pente = jalonFin - jalonDebut;
        return jalonDebut + pente * positionRelative;
    }
}
