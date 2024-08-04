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

    private DbCommand CreateCommandToSelectMeasurementsByThermometer(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "SELECT * " +
                              "FROM measurements " +
                              "JOIN thermometers ON measurements.id_thermometer = thermometers.id " +
                              "WHERE thermometers.name = @thermometerName" +
                              "ORDER BY measurements.id desc" +
                              "LIMIT 1";
        var parameter = command.CreateParameter();
        parameter.ParameterName = "@thermometerName";
        parameter.Value = thermometerName;
        parameter.DbType = DbType.String;
        command.Parameters.Add(parameter);

        return command;
    }

    public Measurement GetLatestMeasurementByThermometerName(string thermometerName)
    {
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectMeasurementsByThermometer(connection, thermometerName))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        reader.Read();
                        return new Measurement(reader.GetString(1), reader.GetString(2));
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
