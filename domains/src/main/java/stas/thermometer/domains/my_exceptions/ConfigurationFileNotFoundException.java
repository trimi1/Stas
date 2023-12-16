package stas.thermometer.domains.my_exceptions;

public class ConfigurationFileNotFoundException extends Exception {
    public ConfigurationFileNotFoundException() {
        super("UTILISATEUR : stas: configuration file not found\n");
    }
}
