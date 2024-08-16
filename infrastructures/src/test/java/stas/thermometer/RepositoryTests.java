//package stas.thermometer;
//
//import org.junit.jupiter.api.*;
//import stas.thermometer.domains.Configuration;
//import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;
//import stas.thermometer.domains.my_exceptions.WrongConnectionException;
//import stas.thermometer.infrastructures.ConnectionDB;
//import stas.thermometer.infrastructures.Repository;
//import stas.thermometer.infrastructures.dto.*;
//
//import java.sql.*;
//import java.time.LocalDateTime;
//
//import static java.time.LocalDateTime.of;
//import static org.junit.jupiter.api.Assertions.*;
//
//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
//public class RepositoryTests {
//    //établir une connexion à la base de données locale
//    private ConnectionDB connectionDB;
//
//    private static String CREATE_TABLE_THERMOMETERS =
//            "create table thermometers " +
//            "(id int generated always as identity primary key, "+
//            "name varchar(40) not null, "+
//            "constraint thermometers_name_unique "+
//            "unique (name))";
//
//    private static String CREATE_TABLE_MEASUREMENTS =
//            "create table measurements " +
//            "(id int generated always as identity primary key, "+
//            "measurement_type varchar(40) not null, "+
//            "timestamp timestamp not null, "+
//            "measurement_value varchar(10) not null, "+
//            "id_thermometer int not null, "+
//            "constraint measurements_thermometers_id_fk "+
//            "foreign key (id_thermometer) references thermometers (id))";
//
//    private static String CREATE_TABLE_ALERTS =
//            "create table alerts " +
//            "(id int generated always as identity primary key, "+
//                    "alert_message varchar(100) not null, "+
//                    "alert_duration varchar(10) not null, "+
//                    "is_alert_finished boolean not null, "+
//                    "start_alert_timestamp timestamp not null, "+
//                    "last_updated_timestamp timestamp not null, "+
//                    "id_measurement int not null, "+
//                    "constraint alerts_measurement_id_fk "+
//                    "foreign key (id_measurement) references measurements (id))";
//
//    public void setUpConnection() throws WrongConnectionException {
//        connectionDB = new ConnectionDB(new Configuration("thermometerOne", "jdbc:derby:../derbyStasTest", "usertest", "1111"));
//    }
//
//    //création des tables dans la base de données
//    public void createTables(String choice){
//        switch (choice) {
//            case "thermometers" -> {
//                try (Connection connection = connectionDB.getConnection()) {
//                    try (Statement statement = connection.createStatement()) {
//                        statement.executeUpdate(CREATE_TABLE_THERMOMETERS);
//                    }
//                } catch (SQLException e) {
//                    e.printStackTrace();
//                }
//            }
//            case "measurements" -> {
//                try (Connection connection = connectionDB.getConnection()) {
//                    try (Statement statement = connection.createStatement()) {
//                        statement.executeUpdate(CREATE_TABLE_MEASUREMENTS);
//                    }
//                } catch (SQLException e) {
//                    e.printStackTrace();
//                }
//            }
//            case "alerts" -> {
//                try (Connection connection = connectionDB.getConnection()) {
//                    try (Statement statement = connection.createStatement()) {
//                        statement.executeUpdate(CREATE_TABLE_ALERTS);
//                    }
//                } catch (SQLException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//    }
//
//    @BeforeEach
//    public void cleanBD(){
//        try {
//            setUpConnection();
//            Connection conn = connectionDB.getConnection();
//            Statement statement = conn.createStatement();
//            //testé si la table existe
//            DatabaseMetaData dbm = conn.getMetaData();
//            ResultSet tables = dbm.getTables(null, null, "alerts".toUpperCase(), null);
//            if (tables.next()) {
//                statement.executeUpdate("DROP TABLE alerts".toUpperCase());
//            }
//            tables = dbm.getTables(null, null, "measurements".toUpperCase(), null);
//            if (tables.next()) {
//                statement.executeUpdate("DROP TABLE measurements".toUpperCase());
//            }
//            tables = dbm.getTables(null, null, "thermometers".toUpperCase(), null);
//            if (tables.next()) {
//                statement.executeUpdate("DROP TABLE thermometers".toUpperCase());
//            }
//        } catch (WrongConnectionException | SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
////    @Test
////    public void ShouldConnectToDerbyDB_When_ConnectionIsCorrect() {
////        try {
////            setUpConnection();
////            //ConnectionDB connectionDB = new ConnectionDB(new Configuration("thermometerOne", "jdbc:derby:../derbyStasTest", "usertest", "1111"));
////            //Connection conn = DriverManager.getConnection("jdbc:derby:../derbyStasTest");
////            if (connectionDB.getConnection() != null) {
////                System.out.println("Dev : Connexion à la base de données réussie.\n");
////            }
////        } catch (WrongConnectionException e) {
////            e.printStackTrace();
////        }
////    }
//
//
//    //|||||||||\\**--**--**--HAPPY PATH--**--**--**//|||||||||\\
//    //-*-*-*-*TESTES saveThermometer() et isThermometerInDB()*-*-*-*-\\
//    // testé si isThermometerInDB() retourne true si le thermomètre est déjà dans la base de données (NE PAS CHANGER L'ORDRE DES TESTES, CELUI-CI DOIT ÊTRE LE PREMIER car il prends 1000 ans à se terminer sans raison apparente)
//    @Test
//    @Order(1)
//    public void ShouldReturnTrue_When_ThermometerIsAlreadyInDB() {
//        // Arrange
//        createTables("thermometers");
//        Repository repository = new Repository(connectionDB, "thermometerOne");
//
//        boolean expectedIsThermometerInDB = true;
//        boolean actualIsThermometerInDB = false;
//
//        // Act
//        try {
//            repository.saveThermometer();
//            actualIsThermometerInDB = repository.isThermometerInDB();
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de la vérification de l'existence du thermomètre dans la base de données.\n");
//        }
//
//        // Assert
//        assertEquals(expectedIsThermometerInDB, actualIsThermometerInDB);
//    }
//
//    // testé si saveThermometer() enregistre un thermomètre dans la base de données
//    @Test
//    @Order(2)
//    public void ShouldSaveThermometer_When_ThermometerIsNotAlreadyInDB() {
//        // Arrange
//        createTables("thermometers");
//        Repository repository = new Repository(connectionDB, "thermometerOne");
//
//        String expectedThermometerName = "thermometerOne";
//        String actualThermometerNameFromDB = null;
//
//        // Act
//        try {
//            repository.saveThermometer();
//
//            //requete pour récupérer le nom du thermomètre dans la base de données et le stocker dans actualThermometerNameFromDB
//            String query = "SELECT name FROM thermometers WHERE name = ?";
//            try (Connection connection = connectionDB.getConnection()) {
//                try (PreparedStatement statement = connection.prepareStatement(query)) {
//                    statement.setString(1, "thermometerOne");
//                    try (ResultSet resultSet = statement.executeQuery()) {
//                        if (resultSet.next()) {
//                            actualThermometerNameFromDB = resultSet.getString("name");
//                        }
//                    }
//                }
//            } catch (SQLException e) {e.printStackTrace();}
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de l'insertion du thermomètre dans la base de données.\n");
//        }
//
//        // Assert
//        assertTrue(expectedThermometerName.equals(actualThermometerNameFromDB));
//    }
//
//
//    //-*-*-*-*TESTES saveMeasurement()*-*-*-*-\\
//    // testé si saveMeasurement() enregistre une mesure dans la base de données
//    @Test
//    @Order(3)
//    public void ShouldSaveMeasurement_When_MeasurementIsCorrect() {
//        // Arrange
//        createTables("thermometers");
//        createTables("measurements");
//        Repository repository = new Repository(connectionDB, "thermometerOne");
//        //DTO measurement
//        MeasurementDTO measurementDTO = new MeasurementDTO("humidité", "50%", Timestamp.valueOf("2023-01-01 00:00:00"));
//        MeasurementDTO actualMeasurementDTOFromDB = null;
//
//        // Act
//        //inséré thermometerOne dans la base de données
//        try {
//            repository.saveThermometer();
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de l'insertion du thermomètre dans la base de données.\n");
//        }
//
//        // Enregistrer la mesure
//        try {
//            repository.saveMeasurement(measurementDTO.typeMeasurement(), measurementDTO.measurementValue(), measurementDTO.dateTime().toLocalDateTime());
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de l'insertion de la mesure dans la base de données.\n");
//        }
//
//        //requete pour récupérer la mesure dans la base de données et la stocker dans actualMeasurementFromDB
//        String query = "SELECT * FROM measurements WHERE measurement_type = ? AND timestamp = ?";
//        try (Connection connection = connectionDB.getConnection()) {
//            try (PreparedStatement statement = connection.prepareStatement(query)) {
//                statement.setString(1, "humidité");
//                statement.setTimestamp(2, Timestamp.valueOf("2023-01-01 00:00:00"));
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    if (resultSet.next()) {
//                        actualMeasurementDTOFromDB = new MeasurementDTO(
//                                resultSet.getString("measurement_type"),
//                                resultSet.getString("measurement_value"),
//                                resultSet.getTimestamp("timestamp"));
//                    }
//                }
//            }
//        } catch (SQLException e) {e.printStackTrace();}
//
//        // Assert
//        assertEquals(measurementDTO, actualMeasurementDTOFromDB);
//    }
//
//    //-*-*-*-*TESTES saveMeasurementWithAlert()*-*-*-*-\\
//    // testé si saveMeasurementWithAlert() enregistre bien une mesure et une alerte dans la base de données
//    @Test
//    @Order(4)
//    public void ShouldSaveMeasurementWithAlert_When_MeasurementIsCorrect() {
//        // Arrange
//        createTables("thermometers");
//        createTables("measurements");
//        createTables("alerts");
//        Repository repository = new Repository(connectionDB, "thermometerOne");
//        String[] measurementsTab = {"humidité", "50%"}; // typeMeasurement, measurementValue
//        String[] alertsTab = {"alerte", "12"}; // alertMessage, alertDuration
//        LocalDateTime[] dateTimeTab = {
//                LocalDateTime.of(2024, 7, 28, 12, 47, 45), // dateTimeMeasurement
//                LocalDateTime.of(2024, 7, 28, 12, 47, 47), // start_alert_datetime
//                LocalDateTime.of(2024, 7, 28, 12, 47, 49), // last_updated_datetime
//                null // end_alert_datetime, pas utilisé dans ce cas-ci
//        };
//
//        MeasurementDTO actualMeasurementDTOFromDB = null;
//        AlertDTO actualAlertDTOFromDB = null;
//
//        // Act
//        try {
//            repository.saveThermometer();
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de l'insertion du thermomètre dans la base de données.\n");
//        }
//
//        try {
//            repository.saveMeasurementWithAlert(measurementsTab, alertsTab, dateTimeTab, false);
//        } catch (Exception e) {
//            fail("Derby : Erreur lors de l'insertion de la mesure et de l'alerte dans la base de données.\n");
//        }
//
//        // Requête pour récupérer la mesure dans la base de données
//        String query = "SELECT * FROM measurements WHERE measurement_type = ? AND timestamp = ?";
//        try (Connection connection = connectionDB.getConnection()) {
//            try (PreparedStatement statement = connection.prepareStatement(query)) {
//                statement.setString(1, measurementsTab[0]);
//                statement.setTimestamp(2, Timestamp.valueOf(dateTimeTab[0]));
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    if (resultSet.next()) {
//                        actualMeasurementDTOFromDB = new MeasurementDTO(
//                                resultSet.getString("measurement_type"),
//                                resultSet.getString("measurement_value"),
//                                resultSet.getTimestamp("timestamp"));
//                    }
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        // Requête pour récupérer l'alerte dans la base de données
//        query = "SELECT * FROM alerts WHERE alert_message = ? AND alert_duration = ? AND start_alert_timestamp = ?";
//        try (Connection connection = connectionDB.getConnection()) {
//            try (PreparedStatement statement = connection.prepareStatement(query)) {
//                statement.setString(1, alertsTab[0]);
//                statement.setString(2, alertsTab[1]);
//                statement.setTimestamp(3, Timestamp.valueOf(dateTimeTab[1]));
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    if (resultSet.next()) {
//                        actualAlertDTOFromDB = new AlertDTO(
//                                resultSet.getString("alert_message"),
//                                resultSet.getString("alert_duration"),
//                                resultSet.getBoolean("is_alert_finished"),
//                                resultSet.getTimestamp("start_alert_timestamp"),
//                                resultSet.getTimestamp("last_updated_timestamp"));
//                    }
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        // Assert
//        assertEquals(measurementsTab[0], actualMeasurementDTOFromDB.typeMeasurement());
//        assertEquals(measurementsTab[1], actualMeasurementDTOFromDB.measurementValue());
//        assertEquals(Timestamp.valueOf(dateTimeTab[0]), actualMeasurementDTOFromDB.dateTime());
//
//        assertEquals(alertsTab[0], actualAlertDTOFromDB.alert_message());
//        assertEquals(alertsTab[1], actualAlertDTOFromDB.alert_duration());
//        assertEquals(false, actualAlertDTOFromDB.is_alert_finished());
//        assertEquals(Timestamp.valueOf(dateTimeTab[1]), actualAlertDTOFromDB.start_alert_datetime());
//        assertEquals(Timestamp.valueOf(dateTimeTab[2]), actualAlertDTOFromDB.last_updated_datetime());
//    }
//
//
//
//    //|||||||||\\**--**--**--CAS DÉGRADÉS--**--**--**//|||||||||\\
//    // testé si saveMeasurement() renvoie UnableToInsertDataException si le thermomètre n'est pas dans la base de données
//    @Test
//    @Order(5)
//    public void Given_ThermometerNull_When_SaveMeasurement_Then_ThrowUnableToInsertDataException() {
//        // Arrange
//        createTables("thermometers");
//        createTables("measurements");
//        Repository repository = new Repository(connectionDB, null);
//        int actualRowsAffected = 0;
//        //DTO measurement
//        MeasurementDTO measurementDTO = new MeasurementDTO("humidité", "50%", Timestamp.valueOf("2023-01-01 00:00:00"));
//
//        // Act
//        //vérifié qu'aucune insertion n'a été faite dans measurements
//        String query = "SELECT * FROM measurements WHERE measurement_type = ? AND timestamp = ?";
//        try (Connection connection = connectionDB.getConnection()) {
//            try (PreparedStatement statement = connection.prepareStatement(query)) {
//                statement.setString(1, "humidité");
//                statement.setTimestamp(2, Timestamp.valueOf("2023-01-01 00:00:00"));
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    if (resultSet.next()) {
//                        actualRowsAffected++;
//                    }
//                }
//            }
//        } catch (SQLException e) {e.printStackTrace();}
//
//        //vérifié si je reçois bien "Utilisateur : stas thermometer : unable to insert data\n"
//        UnableToInsertDataException exception = assertThrows(UnableToInsertDataException.class, () -> {
//            repository.saveMeasurement(measurementDTO.typeMeasurement(), measurementDTO.measurementValue(), measurementDTO.dateTime().toLocalDateTime());// Act & Assert
//        });
//
//        // Assert
//        assertEquals(0, actualRowsAffected);
//        assertEquals("Utilisateur : stas thermometer : unable to insert data\n", exception.getMessage());
//    }
//
//    // testé si saveMeasurementWithAlert() renvoie UnableToInsertDataException si le thermomètre n'est pas dans la base de données
//    @Test
//    @Order(6)
//    public void Given_ThermometerNull_When_SaveMeasurementWithAlert_Then_ThrowUnableToInsertDataException() {
//        // Arrange
//        createTables("thermometers");
//        createTables("measurements");
//        createTables("alerts");
//        Repository repository = new Repository(connectionDB, null);
//        int actualRowsAffected = 0;
//        String[] measurementsAndAlertTab = {"humidité", "50%", "alerte", "12"};
//        LocalDateTime measurementTime = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
//
//        // Act
//        // Vérifier qu'aucune insertion n'a été faite dans measurements
//        String query = "SELECT * FROM measurements WHERE measurement_type = ? AND timestamp = ?";
//        try (Connection connection = connectionDB.getConnection()) {
//            try (PreparedStatement statement = connection.prepareStatement(query)) {
//                statement.setString(1, measurementsAndAlertTab[0]);
//                statement.setTimestamp(2, Timestamp.valueOf(measurementTime));
//                try (ResultSet resultSet = statement.executeQuery()) {
//                    if (resultSet.next()) {
//                        actualRowsAffected++;
//                    }
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        // Vérifier si je reçois bien l'exception UnableToInsertDataException
//        UnableToInsertDataException exception = assertThrows(UnableToInsertDataException.class, () -> {
//            repository.saveMeasurementWithAlert(measurementsAndAlertTab, new String[]{"alerte", "12"}, new LocalDateTime[]{measurementTime, measurementTime.plusSeconds(2), measurementTime.plusSeconds(4)}, false);
//        });
//
//        // Assert
//        assertEquals(0, actualRowsAffected, "Aucune ligne ne devrait être insérée dans la table measurements.");
//        assertEquals("Utilisateur : stas thermometer : unable to insert data\n", exception.getMessage(), "Le message d'erreur doit correspondre à l'exception attendue.");
//    }
//}