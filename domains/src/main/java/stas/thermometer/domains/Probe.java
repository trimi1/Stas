package stas.thermometer.domains;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Probe extends AbstractProbePublisher implements Publisher{
    private final Profile profile;
    private double valeurAjoutTemp = 0.0;
    /*TEST : Observer la température à une heure précise*///private LocalDateTime simulatedTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(3, 0));

    public Probe(Profile profile) {
        super(new ArrayList<>());
        this.profile = profile;
    }

    public void changeMeasurement(char choix, TypeMeasurement typeMeasurement) {
        if (typeMeasurement == TypeMeasurement.TEMPERATURE) {
            this.valeurAjoutTemp += choix == '+' ? 0.5: -0.5;
        } else {
            this.valeurAjoutTemp += choix == '+' ? 0.04: -0.04;
        }
    }

    public void refresh() {
        LocalDateTime timeNow = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        ComputeMeasurement compute = new ComputeMeasurement(profile.jalons(), profile.typeMeasurement());
        double expectedMeasurement = compute.computeRandomMeasuremement(timeNow);
        double actualMeasurement = expectedMeasurement + valeurAjoutTemp;
        Measurement measurement = new Measurement(actualMeasurement, timeNow, profile.typeMeasurement());

        BigDecimal roundedValue = new BigDecimal(Double.toString(expectedMeasurement)).setScale(2, RoundingMode.HALF_UP);
        double roundedExpectedMeasurement = roundedValue.doubleValue();

        notifySubscribers(measurement, roundedExpectedMeasurement);
        /*TEST : faire avancé this.simulatedTime dans le temps*///simulatedTime = simulatedTime.plusMinutes(1);
    }

    @Override
    public void subscribe(Subscriber subscriber) {
        List<Subscriber> probeSubscribers = getProbeSubscribers();
        probeSubscribers.add(subscriber);
    }
}
