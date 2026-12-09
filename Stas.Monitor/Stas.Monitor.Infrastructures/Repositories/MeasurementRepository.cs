using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class MeasurementRepository : IMeasurementRepository
{
    private readonly IDatabaseQueryExecutor _databaseQueryExecutor;
    private static readonly string SelectLastMeasurementsByThermometerQuery = "SELECT m1.measurement_type, m1.measurement_value, m1.timestamp, m1.id " +
                                                                              "FROM measurements m1 " +
                                                                              "JOIN thermometers ON m1.id_thermometer = thermometers.id " +
                                                                              $"WHERE thermometers.name = @thermometerName AND m1.id = ( " +
                                                                              "SELECT MAX(m2.id) " +
                                                                              "FROM measurements m2 " +
                                                                              "WHERE m2.measurement_type = m1.measurement_type AND m2.id_thermometer = m1.id_thermometer " +
                                                                              ");";

    public MeasurementRepository(IDatabaseQueryExecutor databaseQueryExecutor)
    {
        _databaseQueryExecutor = databaseQueryExecutor;
    }

    public ICollection<Measurement> GetLastMeasurementsByThermometerName(string thermometerName)
    {
        return _databaseQueryExecutor.ExecuteQuery(
            SelectLastMeasurementsByThermometerQuery,
            new { thermometerName },
            reader => new Measurement(
                reader.GetString(0),
                reader.GetString(1),
                reader.GetDateTime(2),
                IsLinkedAlert(reader.GetInt32(3))));
    }

    //regarder si l'id de la mesure se trouve dans la table des alertes, si oui, alors true, sinon false
    private bool IsLinkedAlert(int idMeasurement)
    {
        string commandText = "SELECT COUNT(*) FROM alerts a WHERE a.id_measurement = @idMeasurement";
        return _databaseQueryExecutor.ExecuteScalarQuery<int>(commandText, new { idMeasurement }) > 0;
    }
}
