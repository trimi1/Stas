package stas.thermometer.infrastructures;

import stas.thermometer.domains.*;

import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/*Ma base de données :
*/

/* Testes d'acceptation :
• Si je lance l’application et que la BD devient inaccessible, alors à chaque tentative d’insertion
dans la BD, l’application affiche un message de la forme « stas thermometer : unable to insert data ».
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
    public void saveThermometer(String thermometerName) throws IllegalArgumentException{
        try (Connection connection = connectionDB.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_THERMOMETER)) {
                statement.setString(1, thermometerName);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    connection.commit();
                } else {
                    throw new SQLException("stas thermometer : unable to insert data");
                }
            }
        } catch (SQLException e) {
            LOG.error("Erreur lors de l'insertion dans la table thermometers.", e);
        }
    }

    @Override
    public boolean isThermometerInDB(String thermometerName) throws IllegalArgumentException {
        if (thermometerName == null) {
            throw new IllegalArgumentException("Le nom du thermomètre ne peut pas être null.");
        }
        try (Connection connection = connectionDB.getConnection()) {
            String selectThermometer = SELECT_THERMOMETER;

            try (PreparedStatement statement = connection.prepareStatement(selectThermometer)) {
                statement.setString(1, thermometerName);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        LOG.info("INFO : Le thermomètre " + thermometerName + " est déjà dans la base de données.");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            LOG.error("Erreur lors de la recherche du nom du thermomètre dans la table thermometers.", e);
        }
        return false;
    }

    private int getThermometerId(String thermometerName) {
        try (Connection connection = connectionDB.getConnection()) {
            String selectThermometer = SELECT_THERMOMETER;

            try (PreparedStatement statement = connection.prepareStatement(selectThermometer)) {
                statement.setString(1, thermometerName);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getInt("id");
                    }
                }
            }
        } catch (SQLException e) {
            LOG.error("Erreur lors de la recherche du nom du thermomètre dans la table thermometers.", e);
        }
        return 0;
    }

    @Override
    public void saveMeasurementWithAlert(MeasurementAlertDTO measurementAlertDTO) throws SQLException {
        try (Connection connection = connectionDB.getConnection()) {
            connection.setAutoCommit(false);

            int measurementId = insertMeasurement(connection, measurementAlertDTO);

            if (measurementId > 0) {
                insertAlert(connection, measurementAlertDTO.alert());
                connection.commit();
            } else {
                connection.rollback();
            }
        } catch (SQLException e) {
            LOG.error("Dev : Erreur lors de l'insertion dans la table measurements et/ou alert.", e.getMessage());
            throw new SQLException("Utilisateur : Erreur lors de l'insertion dans la table measurements et/ou alert.", e.getMessage());
        }
    }

    private int insertMeasurement(Connection connection, MeasurementAlertDTO measurementAlertDTO) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, measurementAlertDTO.measurement().typeMeasurement().toString());
            statement.setTimestamp(2, Timestamp.valueOf(measurementAlertDTO.measurement().dateTime()));
            statement.setDouble(3, measurementAlertDTO.measurement().temperature());
            statement.setInt(4, getThermometerId(measurementAlertDTO.thermometerName()));

            int rowsAffectedMeasurement = statement.executeUpdate();
            if (rowsAffectedMeasurement <= 0) {
                throw new SQLException("SQLException !!");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Aucun ID généré pour measurement.");
                }
            }
        }
    }

    private void insertAlert(Connection connection, Alert alert) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ALERT)) {
            statement.setDouble(1, alert.getEcart());
            statement.setDouble(2, alert.getExpectedMeasurement());
            statement.setString(3, alert.checkAlert());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected <= 0) {
                throw new SQLException("Insertion de l'alerte échouée, aucune ligne affectée.");
            }
        }
    }

    @Override
    public void saveMeasurement(Measurement measurement, String thermometerName) {
        try (Connection connection = connectionDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_MEASUREMENT)) {
            statement.setString(1, measurement.typeMeasurement().toString());
            statement.setTimestamp(2, Timestamp.valueOf(measurement.dateTime()));
            statement.setDouble(3, measurement.temperature());
            statement.setInt(4, getThermometerId(thermometerName));

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected <= 0) {
                throw new SQLException("stas thermometer : unable to insert data");
            }

            } catch (SQLException ex) {
            LOG.error("Erreur lors de l'insertion dans la table measurements.", ex);
            }
        }
    }
