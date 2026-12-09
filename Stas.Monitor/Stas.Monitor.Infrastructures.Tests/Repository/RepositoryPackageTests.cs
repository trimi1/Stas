using System.Data;
using System.Data.Common;
using System.Data.SQLite;
using NSubstitute;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Infrastructures.Exceptions;
using Stas.Monitor.Infrastructures.Repositories;

namespace Stas.Monitor.Infrastructures.Tests.Repository;

public class RepositoryPackageTests
{
    private const string CreateTableThermometers = "CREATE TABLE  thermometers (" +
                                                  "idThermometer INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                                  "name TEXT NOT NULL, " +
                                                  "isThermometerActive BOOLEAN NOT NULL, " +
                                                  "CONSTRAINT thermometers_name_unique UNIQUE (name));";

    private const string CreateTableMeasurements = "CREATE TABLE measurements (" +
                                                   "idMeasurement INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                                   "measurementType TEXT NOT NULL, " +
                                                   "timestamp DATETIME NOT NULL, " +
                                                   "measurementValue TEXT NOT NULL, " +
                                                   "idThermometer INTEGER NOT NULL, " +
                                                   "CONSTRAINT measurements_thermometers_id_fk FOREIGN KEY (idThermometer) REFERENCES thermometers (idThermometer) ON DELETE CASCADE ON UPDATE CASCADE);";

    private const string CreateTableAlerts = "CREATE TABLE alerts (" +
                                             "idAlert INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                             "alertType TEXT NOT NULL, " +
                                             "alertMessage TEXT NOT NULL, " +
                                             "alertDuration TEXT NOT NULL, " +
                                             "isAlertFinished BOOLEAN NOT NULL, " +
                                             "startAlertTimestamp DATETIME NOT NULL, " +
                                             "lastUpdatedTimestamp DATETIME NOT NULL, " +
                                             "idMeasurement INTEGER NOT NULL, " +
                                             "idThermometer INTEGER NOT NULL, " +
                                             "CONSTRAINT alerts_measurement_id_fk FOREIGN KEY (idMeasurement) REFERENCES measurements (idMeasurement) ON DELETE CASCADE ON UPDATE CASCADE, " +
                                             "CONSTRAINT alerts_thermometer_id_fk FOREIGN KEY (idThermometer) REFERENCES thermometers (idThermometer) ON DELETE CASCADE ON UPDATE CASCADE);";

    private const string CreateTableCommands = "CREATE TABLE command (" +
                                               "idCommand INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                               "probeType TEXT NOT NULL, " +
                                               "isIncrease BOOLEAN NOT NULL, " +
                                               "dateCommand DATETIME NOT NULL, " +
                                               "idThermometer INTEGER NOT NULL, " +
                                               "CONSTRAINT command_thermometer_id_fk FOREIGN KEY (idThermometer) REFERENCES thermometers (idThermometer) ON DELETE CASCADE ON UPDATE CASCADE);";

    private const string Path = "Data Source=DataBaseTester.sqlite;Version=3;";

    [SetUp]
    public void Setup()
    {
        using (var connection = new SQLiteConnection(Path))
        {
            connection.Open();
            using (var command = new SQLiteCommand(connection))
            {
                command.CommandText = "DROP TABLE IF EXISTS alerts";
                command.ExecuteNonQuery();
                command.CommandText = "DROP TABLE IF EXISTS measurements";
                command.ExecuteNonQuery();
                command.CommandText = "DROP TABLE IF EXISTS thermometers";
                command.ExecuteNonQuery();
                command.CommandText = "DROP TABLE IF EXISTS command";
                command.ExecuteNonQuery();
                command.CommandText = CreateTableThermometers;
                command.ExecuteNonQuery();
                command.CommandText = CreateTableMeasurements;
                command.ExecuteNonQuery();
                command.CommandText = CreateTableAlerts;
                command.ExecuteNonQuery();
                command.CommandText = CreateTableCommands;
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO thermometers VALUES (1,'Living Room 1',1)";
                command.ExecuteNonQuery();

                //alertes :
                for (int i = 0; i < 8; i++)
                {
                    string secondes = i == 7 ? "30" : "28";
                    string date = "2024-08-16 19:30:" + secondes;
                    command.CommandText = "INSERT INTO alerts VALUES (@id, 'temperature', 'ALERT SURCHAUFFE', '2', 0, @start, @last, 1, 1)";
                    command.Parameters.Clear();
                    command.Parameters.AddWithValue("@id", i + 1);
                    command.Parameters.AddWithValue("@start", date);
                    command.Parameters.AddWithValue("@last", date);
                    command.ExecuteNonQuery();
                }

                //mesures :
                for(int i = 0; i < 8; i++)
                {
                    string secondes = i == 7 ? "59" : "5" + (i * 2).ToString("D2");
                    string date = "2024-08-16 19:29:" + secondes;
                    command.CommandText = "INSERT INTO measurements VALUES (@id, 'temperature', @date, '20.00', 1)";
                    command.Parameters.Clear();
                    command.Parameters.AddWithValue("@id", i + 1);
                    command.Parameters.AddWithValue("@date", date);
                    command.ExecuteNonQuery();
                }

                //command :
                command.CommandText = "INSERT INTO command VALUES (1, 'temperature', 1, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO command VALUES (2, 'humidity', 1, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO command VALUES (3, 'humidity', 1, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO command VALUES (4, 'temperature', 1, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO command VALUES (5, 'temperature', 0, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
                command.CommandText = "INSERT INTO command VALUES (6, 'humidity', 0, '2021-06-01 12:00:00', 1)";
                command.ExecuteNonQuery();
            }
        }
    }

    //Class AlertRepository :
    [Test]
    public void Should_Return_Alerts_When_GetLastAlertsByThermometerName_Is_Called()
    {
        IDatabaseQueryExecutor databaseQueryExecutor = Substitute.For<IDatabaseQueryExecutor>();
        AlertRepository alertRepository = new AlertRepository(databaseQueryExecutor);
        alertRepository.GetLastAlertsByThermometerName("Living Room 1");
        databaseQueryExecutor.Received(1).ExecuteQuery(Arg.Any<string>(), Arg.Any<object>(), Arg.Any<Func<DbDataReader, Alert>>());
    }

    //Class MeasurementRepository :
    [Test]
    public void Should_Return_Measurements_When_GetLastMeasurementsByThermometerName_Is_Called()
    {
        IDatabaseQueryExecutor databaseQueryExecutor = Substitute.For<IDatabaseQueryExecutor>();
        MeasurementRepository measurementRepository = new MeasurementRepository(databaseQueryExecutor);
        measurementRepository.GetLastMeasurementsByThermometerName("Living Room 1");
        databaseQueryExecutor.Received(1).ExecuteQuery(Arg.Any<string>(), Arg.Any<object>(), Arg.Any<Func<DbDataReader, Measurement>>());
    }

    //Class CommandRepository :
    [Test]
    public void Should_Call_ExecuteDataModification_When_SaveChangeCommand_Is_Called()
    {
        IDatabaseQueryExecutor databaseQueryExecutor = Substitute.For<IDatabaseQueryExecutor>();
        CommandRepository commandRepository = new CommandRepository(databaseQueryExecutor);
        commandRepository.SaveChangeCommand(new MeasurementChangeCommand("Living Room 1", "temperature", true, DateTime.Now));
        databaseQueryExecutor.Received(1).ExecuteDataModification(Arg.Any<string>(), Arg.Any<object>());
    }

    [Test]
    public void Should_Call_ExecuteReader_When_ExecuteQuery_Is_Called()
    {
        // Arrange
        var connectionProviderManager = Substitute.For<IConnectionProviderManager>();
        var commandParameterMapper = Substitute.For<ICommandParameterMapper>();
        var databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);

        var dbConnection = Substitute.For<DbConnection>();
        var dbCommand = Substitute.For<DbCommand>();
        var dbDataReader = Substitute.For<DbDataReader>();

        connectionProviderManager.OpenConnection().Returns(dbConnection);
        dbConnection.CreateCommand().Returns(dbCommand);
        dbCommand.ExecuteReader().Returns(dbDataReader);

        // Act
        databaseQueryExecutor.ExecuteQuery("SELECT * FROM measurements", new { }, reader => new Measurement("temperature", "20.00", DateTime.Now, false));

        // Assert
        dbCommand.Received(1).ExecuteReader();
    }

    [Test]
    public void Should_Call_ExecuteScalar_When_ExecuteScalarQuery_Is_Called()
    {
        // Arrange
        var connectionProviderManager = Substitute.For<IConnectionProviderManager>();
        var commandParameterMapper = Substitute.For<ICommandParameterMapper>();
        var databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);

        var dbConnection = Substitute.For<DbConnection>();
        var dbCommand = Substitute.For<DbCommand>();

        connectionProviderManager.OpenConnection().Returns(dbConnection);
        dbConnection.CreateCommand().Returns(dbCommand);
        dbCommand.ExecuteScalar().Returns(1);

        // Act
        databaseQueryExecutor.ExecuteScalarQuery<int>("SELECT COUNT(*) FROM measurements", new { });

        // Assert
        dbCommand.Received(1).ExecuteScalar();
    }

    [Test]
    public void Should_Call_ExecuteNonQuery_When_ExecuteDataModification_Is_Called()
    {
        // Arrange
        var connectionProviderManager = Substitute.For<IConnectionProviderManager>();
        var commandParameterMapper = Substitute.For<ICommandParameterMapper>();
        var databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);

        var dbConnection = Substitute.For<DbConnection>();
        var dbCommand = Substitute.For<DbCommand>();

        connectionProviderManager.OpenConnection().Returns(dbConnection);
        dbConnection.CreateCommand().Returns(dbCommand);

        // Act
        databaseQueryExecutor.ExecuteDataModification("INSERT INTO measurements VALUES (1, 'temperature', '20.00', '2021-06-01 12:00:00', 1)", new { });

        // Assert
        dbCommand.Received(1).ExecuteNonQuery();
    }

    //|||||||||\\**--**--**--CAS DÉGRADÉS--**--**--**//|||||||||\\
    [Test]
    public void Should_Throw_UnableToReadDataException_When_ExecuteQuery_Throws_Exception()
    {
        // Arrange
        var connectionProviderManager = Substitute.For<IConnectionProviderManager>();
        var commandParameterMapper = Substitute.For<ICommandParameterMapper>();
        var databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);

        var dbConnection = Substitute.For<DbConnection>();
        var dbCommand = Substitute.For<DbCommand>();

        connectionProviderManager.OpenConnection().Returns(dbConnection);
        dbConnection.CreateCommand().Returns(dbCommand);
        dbCommand.ExecuteReader().Returns(x => throw new Exception());

        // Act & Assert
        Assert.Throws<UnableToReadDataException>(() => databaseQueryExecutor.ExecuteQuery("SELECT * FROM measurements", new { }, reader => new Measurement("temperature", "20.00", DateTime.Now, false)));
    }

    [Test]
    public void Should_Throw_UnableToSaveDataException_When_ExecuteDataModification_Throws_Exception()
    {
        // Arrange
        var connectionProviderManager = Substitute.For<IConnectionProviderManager>();
        var commandParameterMapper = Substitute.For<ICommandParameterMapper>();
        var databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);

        var dbConnection = Substitute.For<DbConnection>();
        var dbCommand = Substitute.For<DbCommand>();

        connectionProviderManager.OpenConnection().Returns(dbConnection);
        dbConnection.CreateCommand().Returns(dbCommand);
        dbCommand.ExecuteNonQuery().Returns(x => throw new Exception());

        // Act & Assert
        Assert.Throws<UnableToSaveDataException>(() => databaseQueryExecutor.ExecuteDataModification("INSERT INTO measurements VALUES (1, 'temperature', '20.00', '2021-06-01 12:00:00', 1)", new { }));
    }
}
