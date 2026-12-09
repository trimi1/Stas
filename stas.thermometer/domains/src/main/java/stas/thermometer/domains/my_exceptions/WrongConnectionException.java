package stas.thermometer.domains.my_exceptions;

public class WrongConnectionException extends Exception {
    public WrongConnectionException() {
        super("UTILISATEUR : stas thermometer : unable to connect to the database\n");
    }
}
