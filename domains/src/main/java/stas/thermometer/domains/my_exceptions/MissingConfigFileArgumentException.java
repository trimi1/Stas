package stas.thermometer.domains.my_exceptions;

public class MissingConfigFileArgumentException extends Exception {
    public MissingConfigFileArgumentException() {
        super("UTILISATEUR : stas thermometer : missing config file argument\n");
    }
}
