package stas.thermometer.domains.my_exceptions;

public class MissingPropertyException extends Exception{
    public MissingPropertyException(String message) {
        super(message);
    }
}
