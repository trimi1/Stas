package stas.thermometer.domains;

public interface Subscriber<T, U> {
    void onNext(T measurement, U expectedMeasurement);
}
