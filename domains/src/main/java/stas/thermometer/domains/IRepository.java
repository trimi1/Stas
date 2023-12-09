package stas.thermometer.domains;

import java.sql.SQLException;

public interface IRepository {
    void saveThermometer(String thermometerName);

    boolean isThermometerInDB(String thermometerName);

    void saveMeasurementWithAlert(MeasurementAlertDTO measurementAlertDTO) throws SQLException;

    void saveMeasurement(Measurement measurement, String thermometerName);
}
