package stas.thermometer.domains;

import stas.thermometer.domains.class_for_repository.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

public interface IRepository {
    void saveThermometer(String thermometerName) throws UnableToInsertDataException;

    boolean isThermometerInDB(String thermometerName);

    void saveMeasurementWithAlert(MeasurementAlertDB measurementAlertDB) throws UnableToInsertDataException;

    void saveMeasurement(MeasurementDB measurementDB) throws UnableToInsertDataException;
}
