package stas.thermometer.domains.my_exceptions;

public class UnableToInsertDataException extends Exception {
    public UnableToInsertDataException() {
        super("Utilisateur : stas thermometer : unable to insert data\n");
    }
}
