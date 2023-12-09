package stas.thermometer.domains;
import java.io.IOException;
import java.util.Properties;

public interface ConfigurationReader {
    Properties readConfigProperties() throws IOException;
}