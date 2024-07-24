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

    private static final String INSERT_MEASUREMENT = "INSERT INTO measurements (type_measurement, timestamp, value_measurement, id_thermometer) VALUES (?, ?, ?, ?)";

    private static final String INSERT_ALERT = "INSERT INTO alerts (gap_measurement, expected_measurement, type_label, id_measurement) VALUES (?, ?, ?, ?)";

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
    public boolean isThermometerInDB() throws SQLException{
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
            throw new IllegalArgumentException("Dev : Une erreur de type IllegalArgumentException est survenue.\n");
        }
        catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n", e.getMessage());
            throw new SQLException("Dev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n");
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
            throw new SQLException("Dev : Erreur lors de la recherche du nom du thermomètre dans la table thermometers.\n");
        }
        //return -1;
    }

    @Override
    public void saveMeasurementWithAlert(String[] measurementsAndAlertTab, LocalDateTime dateTime) throws UnableToInsertDataException{
        //String[] measurementsAndAlertTab = {typeMeasurement, measurementFormatted, ecartMeasurementFormatted, expectedMeasurementFormatted, categoryAlert};
        MeasurementDTO measurementDTO = new MeasurementDTO(measurementsAndAlertTab[0], measurementsAndAlertTab[1], Timestamp.valueOf(dateTime));
        AlertDTO alertDTO = new AlertDTO(measurementsAndAlertTab[2], measurementsAndAlertTab[3], measurementsAndAlertTab[4]);
        try (Connection connection = connectionDB.getConnection()) {
            connection.setAutoCommit(false);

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
        } catch (SQLException e) {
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

    private void insertAlert(Connection connection, AlertDTO alert, int measurementId) throws SQLException{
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
                    throw new SQLException("Dev : Insertion de la mesure échouée, aucune ligne affectée.\n");
                }
            }
        } catch (SQLException e) {
            LOG.error("\nDev : Erreur lors de l'insertion dans la table measurements.\n", e.getMessage());
            throw new UnableToInsertDataException();
        }
    }
}
