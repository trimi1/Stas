package stas.thermometer.domains;

public interface Subscriber<T> {
    void onNext(T item, Alert alert);
}
