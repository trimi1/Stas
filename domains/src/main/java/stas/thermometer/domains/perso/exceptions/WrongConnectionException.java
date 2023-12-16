package stas.thermometer.domains.perso.exceptions;

public class WrongConnectionException extends Exception {
    public WrongConnectionException() {
        super("UTILISATEUR : stas thermometer : unable to connect to the database\n");
    }
}
