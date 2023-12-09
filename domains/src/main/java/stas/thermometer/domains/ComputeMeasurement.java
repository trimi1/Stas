package stas.thermometer.domains;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

public class ComputeMeasurement {
    private final Map<String, Double> jalons;
    private final TypeMeasurement typeMeasurement;
    public ComputeMeasurement(Map<String, Double> jalons, TypeMeasurement typeMeasurement) {
        this.jalons = jalons;
        this.typeMeasurement = typeMeasurement;
    }

    public double computeRandomMeasuremement(LocalDateTime timeNow) {
        double error;
        Random random = new Random();
        if (typeMeasurement == TypeMeasurement.TEMPERATURE) {
            error = (random.nextDouble() - 0.5) * 2 * 0.5;
        } else {
            error = (random.nextDouble() - 0.5) * 2 * 0.05;
        }
        return computeExpectedMeasurement(timeNow) + error;
    }

    public double computeExpectedMeasurement(LocalDateTime t) {
        int N = jalons.size();
        double intervalle = 24.0 / N;
        double heureActuelle = t.getHour() + t.getMinute() / 60.0 + t.getSecond() / 3600.0;
        int indiceJalon = (int) Math.floor(heureActuelle / intervalle);
        String jalonDebutString = typeMeasurement == TypeMeasurement.TEMPERATURE ? "j": "h";
        double jalonDebut = jalons.get(jalonDebutString + String.format("%02d", indiceJalon % N));
        double jalonFin = jalons.get(jalonDebutString + String.format("%02d", (indiceJalon + 1) % N));
        double positionRelative = (heureActuelle % intervalle) / intervalle;
        double pente = jalonFin - jalonDebut;
        return jalonDebut + pente * positionRelative;
    }
}
