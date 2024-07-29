package stas.thermometer.infrastructures;

import stas.thermometer.domains.*;

import java.sql.*;
import java.time.LocalDateTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;
import stas.thermometer.infrastructures.dto.AlertDTO;
import stas.thermometer.infrastructures.dto.MeasurementDTO;

public class Repository implements IRepository {
    private final ConnectionDB connectionDB;
    private final String thermometerName;

    private static final Logger LOG = LogManager.getLogger(Repository.class.getName());

    private static final String INSERT_THERMOMETER = "INSERT INTO thermometers (name) VALUES (?)";

    private static final String SELECT_THERMOMETER = "SELECT id FROM thermometers WHERE name = (?)";

    private static final String INSERT_MEASUREMENT = "INSERT INTO measurements (measurement_type, timestamp, measurement_value, id_thermometer) VALUES (?, ?, ?, ?)";

    private static final String INSERT_ALERT = "INSERT INTO alerts (alert_message, alert_duration, is_alert_finished, start_alert_timestamp, last_updated_timestamp, id_measurement) VALUES (?, ?, ?, ?, ?, ?)";

    public Repository(ConnectionDB connectionDB, String thermometerName) {
        this.connectionDB = connectionDB;
        this.thermometerName = thermometerName;
    }
    @Override
    public String getThermometerName() {
        return thermometerName;
    }

    @Override
    public void saveThermometer() throws UnableToInsertDataException{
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
    public boolean isThermometerInDB() throws SQLException, IllegalArgumentException{
        if (thermometerName.isBlank()) {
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
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n", e.getMessage());
            throw new SQLException("Utilisateur : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n");
        }
        return false;
    }


    private int getThermometerId(Connection connection) throws SQLException{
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
            throw new SQLException("Utilisateur : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n");
        }
        //return -1;
    }

    @Override
    public void saveMeasurementWithAlert(String[] measurementsTab, String[] alertsTab, LocalDateTime[] dateTimeTab, boolean isAlertFinished) throws UnableToInsertDataException {
        MeasurementDTO measurementDTO = createMeasurementDTO(measurementsTab, dateTimeTab[0]);
        AlertDTO alertDTO = createAlertDTO(alertsTab, dateTimeTab, isAlertFinished);

        try (Connection connection = connectionDB.getConnection()) {
            connection.setAutoCommit(false);
            performDatabaseOperations(connection, measurementDTO, alertDTO);
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements et/ou alert.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }

    private MeasurementDTO createMeasurementDTO(String[] measurementsTab, LocalDateTime dateTime) {
        //presenter : String[] measurementsTab = {typeMeasurement, measurementFormatted};
        return new MeasurementDTO(measurementsTab[0], measurementsTab[1], Timestamp.valueOf(dateTime));
    }

    private AlertDTO createAlertDTO(String[] alertsTab, LocalDateTime[] dateTimeTab, boolean isAlertFinished) {
        //presenter : String[] alertsTab = {alertMessage, alert_duration};
        //presenter : LocalDateTime[] dateTimeTab = {dateTimeMeasurement, start_alert_datetime, last_updated_datetime, end_alert_datetime};
        if (isAlertFinished) {
            return new AlertDTO(alertsTab[0], alertsTab[1], isAlertFinished, Timestamp.valueOf(dateTimeTab[1]), Timestamp.valueOf(dateTimeTab[3]));
        } else {
            return new AlertDTO(alertsTab[0], alertsTab[1], isAlertFinished, Timestamp.valueOf(dateTimeTab[1]), Timestamp.valueOf(dateTimeTab[2]));
        }
    }

    private void performDatabaseOperations(Connection connection, MeasurementDTO measurementDTO, AlertDTO alertDTO) throws SQLException, UnableToInsertDataException {
        try {
            int measurementId = insertMeasurement(connection, measurementDTO);
            if (measurementId > 0) {
                insertAlert(connection, alertDTO, measurementId);
                connection.commit();
            } else {
                connection.rollback();
            }
        } catch (SQLException e) {
            connection.rollback();
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements et/ou alert.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }

    private int insertMeasurement(Connection connection, MeasurementDTO measurementDTO) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, measurementDTO.typeMeasurement());
            statement.setTimestamp(2, measurementDTO.dateTime());
            statement.setString(3, measurementDTO.measurementValue());
            statement.setInt(4, getThermometerId(connection));

            int rowsAffectedMeasurement = statement.executeUpdate();
            if (rowsAffectedMeasurement <= 0) {
                throw new SQLException("Utilisateur : Insertion de la mesure échouée, aucune ligne affectée.\n");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Utilisateur : Aucun ID généré pour measurement.\n");
                }
            }
        }
    }

    private void insertAlert(Connection connection, AlertDTO alert, int measurementId) throws SQLException{
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ALERT)) {
            statement.setString(1, alert.alert_message());
            statement.setString(2, alert.alert_duration());
            statement.setBoolean(3, alert.is_alert_finished());
            statement.setTimestamp(4, alert.start_alert_datetime());
            statement.setTimestamp(5, alert.last_updated_datetime());
            statement.setInt(6, measurementId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected <= 0) {
                throw new SQLException("Utilisateur : Insertion de l'alerte échouée, aucune ligne affectée.\n");
            }
        }
    }

    @Override
    public void saveMeasurement(String typeMeasurement, String measurement, LocalDateTime dateTime) throws UnableToInsertDataException{
        MeasurementDTO measurementDTO = new MeasurementDTO(typeMeasurement, measurement, Timestamp.valueOf(dateTime));
        try (Connection connection = connectionDB.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT)) {
                statement.setString(1, measurementDTO.typeMeasurement());
                statement.setTimestamp(2, measurementDTO.dateTime());
                statement.setString(3, measurementDTO.measurementValue());
                statement.setInt(4, getThermometerId(connection));

                int rowsAffected = statement.executeUpdate();
                if (rowsAffected <= 0) {
                    throw new SQLException("Utilisateur : Insertion de la mesure échouée, aucune ligne affectée.\n");
                }
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }
}
