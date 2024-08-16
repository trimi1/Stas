package stas.thermometer.domains.my_exceptions;

public class UnableToDeleteDataException extends Exception {
    public UnableToDeleteDataException() {
        super("Utilisateur : stas thermometer : unable to delete data\n");
    }
}
