package stas.thermometer.infrastructures;

import stas.thermometer.domains.Configuration;

import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import stas.thermometer.domains.perso.exceptions.WrongConnectionException;

public class ConnectionDB {
    /* Si je lance l’application avec des données de connexion erronées, alors l’application affiche
un message « stas thermometer : unable to connect to the database »*/

    private Connection conn;
    private final Configuration configuration;

    private static final Logger LOG = LogManager.getLogger(ConnectionDB.class.getName());

    public ConnectionDB(Configuration configuration) throws WrongConnectionException {
        this.configuration = configuration;
        try {
            this.conn = DriverManager.getConnection(configuration.urlDB(), configuration.userDB(), configuration.passwordDB());
            throwExceptionWrongConnection();
        }
        catch (SQLException ex) {
            LOG.error("Dev : SQLException: \n" + ex.getMessage());
            throw new WrongConnectionException();
        }
    }

    public Connection getConnection() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(1)) {
                conn = DriverManager.getConnection(configuration.urlDB(), configuration.userDB(), configuration.passwordDB());
            }
        } catch (SQLException ex) {
            LOG.error("Dev : SQLException: \n" + ex.getMessage());
        }
        return conn;
    }

    private void throwExceptionWrongConnection() throws SQLException {
        if (conn == null || conn.isClosed() || !conn.isValid(1)) {
            throw new SQLException("Dev : ConnectionDB encountered a problem\n");
        }
    }

    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ex) {
            LOG.error("Dev : SQLException: \n" + ex.getMessage());
        }
    }
}

