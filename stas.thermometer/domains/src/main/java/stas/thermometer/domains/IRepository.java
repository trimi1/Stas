package stas.thermometer.domains;

import stas.thermometer.domains.my_exceptions.UnableToDeleteDataException;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;
import stas.thermometer.domains.my_exceptions.UnableToReadDataException;

import java.sql.SQLException;
import java.time.LocalDateTime;

public interface IRepository {
    String getThermometerName() throws SQLException;

    void saveThermometer() throws UnableToInsertDataException;

    boolean isThermometerInDB() throws SQLException;

    void saveMeasurementWithAlert(String[] measurementsTab, String[] alertsTab, LocalDateTime[] dateTimeTab, boolean isAlertFinished) throws UnableToInsertDataException;

    void saveMeasurement(String typeMeasurement, String measurement, LocalDateTime dateTime) throws UnableToInsertDataException;

    void setThermometerOff(String thermometerName, boolean thermometerStatus) throws UnableToInsertDataException;

    MeasurementChangeCommand getLatestMeasurementChangeCommand() throws UnableToReadDataException;

    void deleteLatestMeasurementChangeCommand() throws UnableToDeleteDataException;
}
