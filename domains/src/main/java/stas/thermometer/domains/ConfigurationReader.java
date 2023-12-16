package stas.thermometer.domains;
import stas.thermometer.domains.perso.exceptions.ConfigurationFileNotFoundException;
import stas.thermometer.domains.perso.exceptions.MissingPropertyException;

import java.io.IOException;
import java.util.Properties;

public interface ConfigurationReader {
    Properties readConfigProperties() throws IOException, ConfigurationFileNotFoundException, MissingPropertyException;
}