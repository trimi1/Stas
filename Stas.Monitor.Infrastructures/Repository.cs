using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures;

using MySql.Data.MySqlClient;

public class Repository : IRepository
{
    private ConnectionDb _connectionDb;

    private static readonly string SelectThermometerNames = "SELECT *" +
                                                            "FROM thermometers";

    private static readonly string SelectMeasurementsByThermo = "SELECT m.id as MeasurementId," +
                                                                "m.type_measurement as TypeMeasurement," +
                                                                "m.value_measurement as ValueMeasurement," +
                                                                "m.timestamp as Timestamp," +
                                                                "a.gap_measurement as GapMeasurement" +
                                                                "FROM measurements m LEFT JOIN alerts a ON m.id = a.id_measurement" +
                                                                "WHERE m.id_thermometer = ?";

    public Repository(ConnectionDb connectionDb)
    {
        _connectionDb = connectionDb;
    }

    // public ICollection<Measurement> FilterMeasurementsByType(ICollection<Measurement> measurements, string TypeMeasurementArg)
    // {
    //     return measurements.Where(m => m.TypeMeasurement == TypeMeasurementArg).ToList();
    // }

    // public ISet<string> GetThermometerNames()
    // {
    //     using var connection = new MySqlConnection(_connectionString);
    //     connection.Open();
    //     using var command = new MySqlCommand(SelectThermometerNames, connection);
    //     using var reader = command.ExecuteReader();
    //     ISet<string> thermometerNames = new HashSet<string>();
    //     while (reader.Read())
    //     {
    //         thermometerNames.Add(reader.GetString(1));
    //     }
    //
    //     return thermometerNames;
    // }
    //
    // // Methode qui retourne une liste de mesures d'un thermomètre. Si une mesure n'a pas d'alerte, dans le record Measurement, gapMeasurement = null
    // public IList<Measurement> GetMeasurementsByThermometerName(string thermometerName)
    // {
    //     var measurements = new List<Measurement>();
    //     using var connection = new MySqlConnection(_connectionString);
    //     connection.Open();
    //     using var command = new MySqlCommand(SelectMeasurementsByThermo, connection);
    //     command.Parameters.AddWithValue("id_thermometer", thermometerName);
    //
    //     using var reader = command.ExecuteReader();
    //     while (reader.Read())
    //     {
    //         measurements.Add(new Measurement(reader.GetString(1), reader.GetString(2), reader.GetDateTime(3), reader.GetString(4)));
    //     }
    //
    //     return measurements;
    // }



    public ISet<string> GetThermometerNames()
    {
        using var connection = _connectionDb.GetConnection();
        using var command = new MySqlCommand(SelectThermometerNames, connection);
        using var reader = command.ExecuteReader();
        ISet<string> thermometerNames = new HashSet<string>();
        while (reader.Read())
        {
            thermometerNames.Add(reader.GetString(1));
        }

        return thermometerNames;
    }

    //TODO : Y a un truc incohérent entre tes tables qui sont bonne normalement et ce qui est écrit en dessous et du coup certaine de tes classe (Measurement, etc) A REVOIR
    // Methode qui retourne une liste de mesures d'un thermomètre. Si une mesure n'a pas d'alerte, dans le record Measurement, gapMeasurement = null
    public IList<Measurement> GetMeasurementsByThermometerName(string thermometerName)
    {
        var measurements = new List<Measurement>();
        using var connection = _connectionDb.GetConnection();
        using var command = new MySqlCommand(SelectMeasurementsByThermo, connection);
        command.Parameters.AddWithValue("id_thermometer", thermometerName);

        using var reader = command.ExecuteReader();
        while (reader.Read())
        {
            measurements.Add(new Measurement(reader.GetString(1), reader.GetDateTime(2), reader.GetString(3), reader.GetString(4)));
        }

        return measurements;
    }
}
