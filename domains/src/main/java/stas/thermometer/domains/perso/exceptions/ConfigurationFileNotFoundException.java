package stas.thermometer.domains.perso.exceptions;

public class ConfigurationFileNotFoundException extends Exception {
    public ConfigurationFileNotFoundException() {
        super("UTILISATEUR : stas: configuration file not found\n");
    }
}
