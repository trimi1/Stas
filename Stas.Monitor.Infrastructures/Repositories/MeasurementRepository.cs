using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class MeasurementRepository : RepositoryBase, IMeasurementRepository
{
    private readonly IDataMapper _dataMapper;

    public MeasurementRepository(string connectionString, string providerName, IDataMapper dataMapper) : base(connectionString, providerName)
    {
        _dataMapper = dataMapper;
    }

    private DbCommand CreateCommandToSelectLastMeasurementsByThermometer(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "SELECT measurements.measurement_type, measurements.measurement_value, measurements.timestamp, measurements.id FROM measurements " +
                              "JOIN thermometers ON measurements.id_thermometer = thermometers.id " +
                              $"WHERE thermometers.name = '{thermometerName}'" + "AND measurements.timestamp = (" +
                              "SELECT MAX(timestamp) " +
                              "FROM measurements " +
                              "JOIN thermometers ON measurements.id_thermometer = thermometers.id " +
                              $"WHERE thermometers.name = '{thermometerName}')";
        _dataMapper.MapParameters(command, new { thermometerName });

        return command;
    }

    public ICollection<Measurement> GetLastMeasurementsByThermometerName(string thermometerName)
    {
        var measurements = new List<Measurement>();
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectLastMeasurementsByThermometer(connection, thermometerName))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            measurements.Add(new Measurement(reader.GetString(0), reader.GetString(1), reader.GetDateTime(2), IsLinkedAlert(reader.GetInt32(3))));
                        }

                        return measurements;
                    }
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }

    //IsLinkedAlert : regarder si l'id de la mesure se trouve dans la table des alertes, si oui, alors true, sinon false
    private bool IsLinkedAlert(int idMeasurement)
    {
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = "SELECT COUNT(*) FROM alerts a WHERE a.id_measurement = @idMeasurement";
                    _dataMapper.MapParameters(command, new { idMeasurement });

                    return (long)command.ExecuteScalar() > 0;
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }
}
