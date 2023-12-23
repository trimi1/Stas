package stas.thermometer.domains;

public interface Publisher<T> {
    void subscribe(Subscriber<T> subscriber);
}