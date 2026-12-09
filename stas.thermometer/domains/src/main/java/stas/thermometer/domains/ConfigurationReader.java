package stas.thermometer.domains;
import stas.thermometer.domains.my_exceptions.ConfigurationFileNotFoundException;
import stas.thermometer.domains.my_exceptions.MissingPropertyException;

import java.io.IOException;
import java.util.Properties;

public interface ConfigurationReader {
    Properties readConfigProperties() throws IOException, ConfigurationFileNotFoundException, MissingPropertyException;
}