package stas.thermometer.domains;

import stas.thermometer.domains.persoExceptions.UnableToInsertDataException;

import java.sql.SQLException;

public interface IRepository {
    void saveThermometer(String thermometerName) throws UnableToInsertDataException;

    boolean isThermometerInDB(String thermometerName);

    void saveMeasurementWithAlert(MeasurementAlertDTO measurementAlertDTO) throws UnableToInsertDataException;

    void saveMeasurement(Measurement measurement, String thermometerName) throws UnableToInsertDataException;
}
