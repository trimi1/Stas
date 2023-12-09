package stas.thermometer.domains;

import java.util.List;

public abstract class AbstractProbePublisher {
    private final List<Subscriber> probeSubscribers;

    public AbstractProbePublisher(List<Subscriber> probeSubscribers) {
        this.probeSubscribers = probeSubscribers;
    }

    public void notifySubscribers(Measurement measurement, double expectedMeasurement){
        if (!this.probeSubscribers.isEmpty()) {
            for (Subscriber s : this.probeSubscribers) {
                if (s != null) {
                    s.onNext(measurement, expectedMeasurement);
                }
            }
        }
    }

    public List<Subscriber> getProbeSubscribers() {
        return probeSubscribers;
    }
}
