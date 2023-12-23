package stas.thermometer.presentations;

@FunctionalInterface
public interface FunctionalFormater<T> {
    String format(String format, T item);
}