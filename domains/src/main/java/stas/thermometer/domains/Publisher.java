package stas.thermometer.domains;

public interface Publisher {
    void subscribe(Subscriber subscriber);
}
