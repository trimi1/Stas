package stas.thermometer.domains;

import stas.thermometer.domains.my_exceptions.UnableToDeleteDataException;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;
import stas.thermometer.domains.my_exceptions.UnableToReadDataException;

import java.sql.SQLException;
import java.time.LocalDateTime;

public interface IRepository {
    String getThermometerName() throws SQLException;//TODO: debrifing aout : faut créé une exception personnalisé et la "thorw"
    //TODO: en catchant d'abord une SQLException ou autre exception du style sqlexception
    // (tu pourrait avoir une classe repository pour l'XML mais qui implémenterait simplement ton interface IRepository, sans changement/modification à faire pour ton interface IRepository,
    // d'ou l'interet d'avoir des exception personnalisé et ne plus throw des truc spécifique à SQL alors que tu pourrais avoir du xml ou autre chose)
    // ex : RepositoryXML implements IRepository ---> les méthodes établie dans IRepository ne change pas ni pour le SQL ni pour le XML (ou autre)

    void saveThermometer() throws UnableToInsertDataException;

    boolean isThermometerInDB() throws UnableToInsertDataException;

    void saveMeasurementWithAlert(String[] measurementsTab, String[] alertsTab, LocalDateTime[] dateTimeTab, boolean isAlertFinished) throws UnableToInsertDataException;

    void saveMeasurement(String typeMeasurement, String measurement, LocalDateTime dateTime) throws UnableToInsertDataException;

    void setThermometerOff(String thermometerName, boolean thermometerStatus) throws UnableToInsertDataException;

    MeasurementChangeCommand getLatestMeasurementChangeCommand() throws UnableToReadDataException;

    void deleteLatestMeasurementChangeCommand() throws UnableToDeleteDataException;
}
