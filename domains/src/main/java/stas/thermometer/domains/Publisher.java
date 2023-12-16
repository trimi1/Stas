package stas.thermometer.domains;

public interface Publisher {
    void subscribe(Subscriber subscriber);
}

//public interface Publisher<T, U> {
//    void subscribe(Subscriber<T, U> subscriber);
//}