package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.Configuration;
import stas.thermometer.domains.my_exceptions.WrongConnectionException;
import stas.thermometer.infrastructures.ConnectionDB;
import stas.thermometer.infrastructures.Repository;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class ConnectionDBTests {
    //|||||||||\\**--**--**--HAPPY PATH--**--**--**//|||||||||\\
    //-*-*-*-*TESTES closeConnection()*-*-*-*-\\
    // testé si closeConnection() ferme bien la connexion à la base de données
    @Test
    public void ShouldCloseConnection_When_ConnectionIsCorrect() throws WrongConnectionException, SQLException, NoSuchFieldException, IllegalAccessException {
        // Arrange
        ConnectionDB connectionDB = new ConnectionDB(new Configuration("thermometerOne", "jdbc:derby:../derbyStasTest", "usertest", "1111"));

        // Act
        connectionDB.closeConnection();

        Field connField = ConnectionDB.class.getDeclaredField("conn");
        connField.setAccessible(true);
        Connection conn = (Connection) connField.get(connectionDB);

        // Assert
        assertFalse(conn.isValid(1));
        assertTrue(conn.isClosed());
    }

    //-*-*-*-*TESTES getConnection()*-*-*-*-\\
    // testé si getConnection() renvoie bien une connexion de la base de données
    @Test
    public void ShouldGetConnection_When_ConnectionIsCorrect() throws WrongConnectionException, SQLException {
        // Arrange
        ConnectionDB connectionDB = new ConnectionDB(new Configuration("thermometerOne", "jdbc:derby:../derbyStasTest", "usertest", "1111"));

        // Act
        Connection conn = connectionDB.getConnection();

        // Assert
        assertTrue(conn.isValid(1));
        assertFalse(conn.isClosed());
    }


    //|||||||||\\**--**--**--CAS DÉGRADÉS--**--**--**//|||||||||\\
    // testé si ConnectionDB lance bien une exception si la connexion à la base de données est incorrecte
    @Test
    public void ShouldThrowException_When_ConnectionIsIncorrect() throws WrongConnectionException, SQLException {
        // Assert
        assertThrows(WrongConnectionException.class, () -> new ConnectionDB(new Configuration("thermometerOne", "jdbc:derby:../WrongUrlTest", "usertest", "1111")));
    }
}
