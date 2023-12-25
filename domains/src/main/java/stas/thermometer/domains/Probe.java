package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Probe extends AbstractPublisher<Measurement>{
    private final ThermometerData thermometerData;
    private double valeurAjoutTemp = 0.0;
    /*TEST : Observer la température à une heure précise*///private LocalDateTime simulatedTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(3, 0));

    public Probe(ThermometerData thermometerData) {
        this.thermometerData = thermometerData;
    }

    public ThermometerData getThermometerData() {
        return thermometerData;
    }

    public void changeMeasurement(char choix) {
        double ajoutMeasurement = thermometerData.getIncrementValue();
        this.valeurAjoutTemp += choix == '+' ? ajoutMeasurement : -ajoutMeasurement;
    }

    public void refresh() {
        LocalDateTime timeNow = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        ComputeMeasurement compute = new ComputeMeasurement(thermometerData);
        double expectedMeasurement = compute.computeRandomMeasurement(timeNow);
        double roundedExpectedMeasurement = (new BigDecimal(Double.toString(expectedMeasurement)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        double actualMeasurement = roundedExpectedMeasurement + valeurAjoutTemp;
        Measurement measurement = new Measurement(actualMeasurement, timeNow, roundedExpectedMeasurement, thermometerData.typeMeasurement());

        super.notifySubscribers(measurement);
        /*TEST : faire avancé this.simulatedTime dans le temps*///simulatedTime = simulatedTime.plusMinutes(1);
    }
}
