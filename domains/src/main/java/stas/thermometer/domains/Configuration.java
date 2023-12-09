package stas.thermometer.domains;
public record Configuration(String thermometerName, String dateTimeFormat, String temperatureFormat, String humidityFormat, String urlDB, String userDB, String passwordDB) {}
