using System.Data;
using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class AlertRepository : RepositoryBase, IAlertRepository
{
    public AlertRepository(string connectionString, string providerName) : base(connectionString, providerName)
    {
    }

    private DbCommand CreateCommandToSelectAlertsByThermometer(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "select * " +
                              "from alerts " +
                              "join measurements on alerts.id_measurement = measurements.id " +
                              "join thermometers on measurements.id_thermometer = thermometers.id " +
                              "where thermometers.name = @thermometerName";
        var parameter = command.CreateParameter();
        parameter.ParameterName = "@thermometerName";
        parameter.Value = thermometerName;
        parameter.DbType = DbType.String;
        command.Parameters.Add(parameter);

        return command;
    }

    public ICollection<Alert> GetAlertsByMeasurementId(int measurementId)
    {
        try
        {
            var alerts = new List<Alert>();
            using (DbConnection connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectAlertsByThermometer(connection, measurementId.ToString()))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            alerts.Add(new Alert(reader.GetString(1), reader.GetString(2), reader.GetBoolean(4), new AlertTiming(reader.GetString(3), reader.GetDateTime(5), reader.GetDateTime(6))));
                        }
                    }
                }
            }

            return alerts;
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }
}
