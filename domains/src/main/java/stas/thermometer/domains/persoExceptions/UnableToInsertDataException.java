package stas.thermometer.domains.persoExceptions;

import java.sql.SQLException;

public class UnableToInsertDataException extends Exception {
    public UnableToInsertDataException() {
        super("Utilisateur : stas thermometer : unable to insert data\n");
    }
}
