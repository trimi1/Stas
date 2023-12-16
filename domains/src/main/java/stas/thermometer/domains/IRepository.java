package stas.thermometer.domains;

import stas.thermometer.domains.perso.exceptions.UnableToInsertDataException;

public interface IRepository {
    void saveThermometer(String thermometerName) throws UnableToInsertDataException;

    boolean isThermometerInDB(String thermometerName);

    void saveMeasurementWithAlert(MeasurementAlertDTO measurementAlertDTO) throws UnableToInsertDataException;

    void saveMeasurement(Measurement measurement, String measurementFormatted, String thermometerName) throws UnableToInsertDataException;
}
