package stas.thermometer.domains.perso.exceptions;

public class MissingConfigFilePathArgumentException extends Exception {
    public MissingConfigFilePathArgumentException() {
        super("UTILISATEUR : stas thermometer : missing config file path argument\n");
    }
}