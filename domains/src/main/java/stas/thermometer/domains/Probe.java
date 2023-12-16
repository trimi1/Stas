package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Probe extends AbstractProbePublisher implements Publisher{
    private final ThermometerData thermometerData;
    private double valeurAjoutTemp = 0.0;
    /*TEST : Observer la température à une heure précise*///private LocalDateTime simulatedTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(3, 0));

    public Probe(ThermometerData thermometerData) {
        super(new ArrayList<>());
        this.thermometerData = thermometerData;
    }

    public ThermometerData getThermometerData() {
        return thermometerData;
    }

    public void changeMeasurement(char choix) {
        double ajoutMeasurement = thermometerData.getValueToChange();
        this.valeurAjoutTemp += choix == '+' ? ajoutMeasurement : -ajoutMeasurement;
    }

    public void refresh() {
        LocalDateTime timeNow = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        ComputeMeasurement compute = new ComputeMeasurement(thermometerData);
        double expectedMeasurement = compute.computeRandomMeasuremement(timeNow);
        double roundedExpectedMeasurement = (new BigDecimal(Double.toString(expectedMeasurement)).setScale(2, RoundingMode.HALF_UP)).doubleValue();
        double actualMeasurement = expectedMeasurement + valeurAjoutTemp;
        Measurement measurement = new Measurement(actualMeasurement, timeNow, thermometerData.typeMeasurement());

        notifySubscribers(measurement, roundedExpectedMeasurement);
        /*TEST : faire avancé this.simulatedTime dans le temps*///simulatedTime = simulatedTime.plusMinutes(1);
    }

    @Override
    public void subscribe(Subscriber subscriber) {
        List<Subscriber> probeSubscribers = getProbeSubscribers();
        probeSubscribers.add(subscriber);
    }
}
