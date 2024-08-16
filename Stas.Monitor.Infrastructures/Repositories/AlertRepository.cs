using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class AlertRepository : IAlertRepository
{
    private readonly IDatabaseQueryExecutor _databaseQueryExecutor;

    private static readonly string SelectLastAlertsByThermometerNameQuery = "SELECT a1.alert_type, a1.alert_message, a1.alert_duration, a1.is_alert_finished, a1.start_alert_timestamp, a1.last_updated_timestamp " +
                                                                            "FROM alerts a1 " +
                                                                            "JOIN thermometers ON a1.id_thermometer = thermometers.id " +
                                                                            "WHERE thermometers.name = @thermometerName AND a1.id = ( " +
                                                                            "SELECT MAX(a2.id) " +
                                                                            "FROM alerts a2 " +
                                                                            "WHERE a2.alert_type = a1.alert_type AND a2.id_thermometer = a1.id_thermometer " +
                                                                            ");";

    public AlertRepository(IDatabaseQueryExecutor databaseQueryExecutor)
    {
        _databaseQueryExecutor = databaseQueryExecutor;
    }

    public ICollection<Alert> GetLastAlertsByThermometerName(string thermometerName)
    {
        return _databaseQueryExecutor.ExecuteQuery(
            SelectLastAlertsByThermometerNameQuery,
            new { thermometerName },
            reader => new Alert(
                reader.GetString(0),
                reader.GetString(1),
                reader.GetBoolean(3),
                new AlertTiming(
                    reader.GetString(2),
                    reader.GetDateTime(4),
                    reader.GetDateTime(5))));
    }
}
