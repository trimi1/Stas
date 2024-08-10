using System.Data;
using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class MeasurementRepository : RepositoryBase, IMeasurementRepository
{
    public MeasurementRepository(string connectionString, string providerName) : base(connectionString, providerName)
    {
    }

    private DbCommand CreateCommandToSelectLastMeasurementsByThermometer(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "SELECT * " +
                              "FROM measurements " +
                              "JOIN thermometers ON measurements.id_thermometer = thermometers.id " +
                              $"WHERE thermometers.name = '{thermometerName}'" + "AND measurements.timestamp = (" +
                              "SELECT MAX(timestamp) " +
                              "FROM measurements " +
                              "JOIN thermometers ON measurements.id_thermometer = thermometers.id " +
                              $"WHERE thermometers.name = '{thermometerName}')";
        var parameter = command.CreateParameter();
        parameter.ParameterName = "@thermometerName";
        parameter.Value = thermometerName;
        parameter.DbType = DbType.String;
        command.Parameters.Add(parameter);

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
                            measurements.Add(new Measurement(reader.GetString(1), reader.GetString(3), reader.GetDateTime(2)));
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
