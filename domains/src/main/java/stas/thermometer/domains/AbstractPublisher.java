package stas.thermometer.domains;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractPublisher<T> implements Publisher<T> {
    private final List<Subscriber<T>> subscribers = new ArrayList<>();

    @Override
    public void subscribe(Subscriber<T> subscriber) {
        this.subscribers.add(subscriber);
    }

    public void notifySubscribers(T item){
        for (Subscriber<T> s : this.subscribers) {
            s.onNext(item);
        }
    }

    public List<Subscriber<T>> getProbeSubscribers() {
        return subscribers;
    }
}
