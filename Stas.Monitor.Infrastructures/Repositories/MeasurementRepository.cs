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
        command.CommandText = "SELECT measurements.measurement_type, measurements.measurement_value FROM measurements " +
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
                            measurements.Add(new Measurement(reader.GetString(0), reader.GetString(1)));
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
}
