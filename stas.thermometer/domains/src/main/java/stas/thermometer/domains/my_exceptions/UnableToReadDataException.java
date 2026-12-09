package stas.thermometer.domains.my_exceptions;

public class UnableToReadDataException extends Exception {
    public UnableToReadDataException() {
        super("Utilisateur : stas thermometer : unable to insert data\n");
    }
}
