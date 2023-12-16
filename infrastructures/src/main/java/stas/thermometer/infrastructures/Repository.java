package stas.thermometer.infrastructures;

import stas.thermometer.domains.*;

import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.domains.class_for_repository.*;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;

/*Ma base de données :
*/

public class Repository implements IRepository {
    private final ConnectionDB connectionDB;

    private static final Logger LOG = LogManager.getLogger(Repository.class.getName());

    private static final String INSERT_THERMOMETER = "INSERT INTO thermometers (name) VALUES (?)";

    private static final String SELECT_THERMOMETER = "SELECT id FROM thermometers WHERE name = (?)";

    private static final String INSERT_MEASUREMENT = "INSERT INTO measurements (type_measurement, timestamp, value_measurement, id_thermometer) VALUES (?, ?, ?, ?)";

    private static final String INSERT_ALERT = "INSERT INTO alerts (gap_measurement, expected_measurement, type_label, id_measurement) VALUES (?, ?, ?, ?)";

    public Repository(ConnectionDB connectionDB) {
        this.connectionDB = connectionDB;
    }

    @Override
    public void saveThermometer(String thermometerName) throws UnableToInsertDataException{
        try (Connection connection = connectionDB.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_THERMOMETER)) {
                statement.setString(1, thermometerName);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected <= 0) {
                    throw new SQLException("Dev : Insertion du thermomètre échouée, aucune ligne affectée.\n");
                }
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table thermometers.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }

    @Override
    public boolean isThermometerInDB(String thermometerName) {
        if (thermometerName == null) {
            throw new IllegalArgumentException("Dev : Le nom du thermomètre ne peut pas être null.\n");
        }
        try (Connection connection = connectionDB.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_THERMOMETER)) {
                statement.setString(1, thermometerName);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        LOG.info("INFO Dev: Le thermomètre " + thermometerName + " est déjà dans la base de données.\n");
                        return true;
                    }
                }
            }
        }catch (IllegalArgumentException e) {
            LOG.error(e.getMessage());
        }
        catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n", e.getMessage());
        }
        return false;
    }
    /**
     * Recherche l'id du thermomètre dans la BD
     * @param connection : la connection à la BD
     * @param thermometerName : le nom du thermomètre
     * @return : l'id du thermomètre
     * @throws SQLException : si la recherche échoue
     */
    private int getThermometerId(Connection connection, String thermometerName) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_THERMOMETER)) {
            statement.setString(1, thermometerName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
                else {
                    throw new SQLException("Dev : Aucun thermomètre trouvé avec le nom " + thermometerName + ".\n");
                }
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n", e.getMessage());
        }
        return -1;
    }
    /**
     * Sauvegarde la mesure et l'alerte qui lui est liée dans la BD
     * @param measurementAlertDB : la mesure et l'alerte à sauvegarder
     * @throws UnableToInsertDataException : si l'insertion échoue
     */
    @Override
    public void saveMeasurementWithAlert(MeasurementAlertDB measurementAlertDB) throws UnableToInsertDataException{
        try (Connection connection = connectionDB.getConnection()) {
            connection.setAutoCommit(false);

            int measurementId = insertMeasurement(connection, measurementAlertDB);

            if (measurementId > 0) {
                insertAlert(connection, measurementAlertDB.alertDB(), measurementId);
                connection.commit();
            } else {
                connection.rollback();
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements et/ou alert.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }
    /**
     * Sauvegarde la mesure dans la BD
     * @param connection : la connection à la BD
     * @param measurementAlertDB : la mesure et l'alerte à sauvegarder
     * @return : l'id de la mesure
     * @throws SQLException : si l'insertion échoue
     */
    private int insertMeasurement(Connection connection, MeasurementAlertDB measurementAlertDB) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, measurementAlertDB.measurementDB().typeMeasurement());
            statement.setTimestamp(2, Timestamp.valueOf(measurementAlertDB.measurementDB().dateTime()));
            statement.setString(3, measurementAlertDB.measurementDB().measurementValue());
            statement.setInt(4, getThermometerId(connection, measurementAlertDB.measurementDB().thermometerName()));

            int rowsAffectedMeasurement = statement.executeUpdate();
            if (rowsAffectedMeasurement <= 0) {
                throw new SQLException("Dev : Insertion de la mesure échouée, aucune ligne affectée.\n");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Dev : Aucun ID généré pour measurement.\n");
                }
            }
        }
    }
    /**
     * Sauvegarde l'alerte dans la BD liée à la mesure
     * @param connection : la connection à la BD
     * @param alert : l'alerte à sauvegarder
     * @param measurementId : l'id de la mesure
     * @throws SQLException : si l'insertion échoue
     */
    private void insertAlert(Connection connection, AlertDB alert, int measurementId) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ALERT)) {
            statement.setString(1, alert.gapMeasurement());
            statement.setString(2, alert.expectedMeasurement());
            statement.setString(3, alert.alertMessage());
            statement.setInt(4, measurementId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected <= 0) {
                throw new SQLException("Dev : Insertion de l'alerte échouée, aucune ligne affectée.\n");
            }
        }
    }
    /**
     * Sauvegarde la mesure dans la BD
     * @param measurementDB : la mesure à sauvegarder
     * @throws UnableToInsertDataException : si l'insertion échoue
     */
    @Override
    public void saveMeasurement(MeasurementDB measurementDB) throws UnableToInsertDataException{
        try (Connection connection = connectionDB.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT)) {
                statement.setString(1, measurementDB.typeMeasurement());
                statement.setTimestamp(2, Timestamp.valueOf(measurementDB.dateTime()));
                statement.setString(3, measurementDB.measurementValue());
                statement.setInt(4, getThermometerId(connection, measurementDB.thermometerName()));

                int rowsAffected = statement.executeUpdate();
                if (rowsAffected <= 0) {
                    throw new SQLException("Dev : Insertion de la mesure échouée, aucune ligne affectée.\n");
                }
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }
}
