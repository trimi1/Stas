using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class AlertRepository : RepositoryBase, IAlertRepository
{
    private readonly IDataMapper _dataMapper;

    public AlertRepository(string connectionString, string? providerName, IDataMapper dataMapper) : base(connectionString, providerName)
    {
        _dataMapper = dataMapper;
    }

    private DbCommand CreateCommandToSelectLastAlertsByThermometer(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "SELECT a.* " +
                              "FROM alerts a " +
                              "JOIN thermometers ON a.id_thermometer = thermometers.id " +
                              "WHERE thermometers.name = @thermometerName AND a.id = ( " +
                              "SELECT MAX(id) " +
                              "FROM alerts " +
                              "WHERE alert_type = a.alert_type " +
                              ")";
        _dataMapper.MapParameters(command, new { thermometerName });

        return command;
    }

    public ICollection<Alert> GetLastAlertsByThermometerName(string thermometerName)
    {
        try
        {
            var alerts = new List<Alert>();
            using (DbConnection connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectLastAlertsByThermometer(connection, thermometerName))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            Console.WriteLine("\n-----\n");
                            // Console.WriteLine(reader.GetString(1));
                            // Console.WriteLine(reader.GetString(2));
                            // Console.WriteLine(reader.GetBoolean(4));
                            // Console.WriteLine(reader.GetString(3));
                            // Console.WriteLine(reader.GetDateTime(5));
                            // Console.WriteLine(reader.GetDateTime(6));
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
