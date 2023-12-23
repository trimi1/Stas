package stas.thermometer.domains;

import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

public interface IRepository {
    String getThermometerName();

    void saveThermometer() throws UnableToInsertDataException;

    boolean isThermometerInDB();

    void saveMeasurementWithAlert(String[] measurementsAndAlertTab) throws UnableToInsertDataException;

    void saveMeasurement(String typeMeasurement, String measurement, String dateTime) throws UnableToInsertDataException;
}
