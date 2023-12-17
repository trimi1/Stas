using MySqlX.XDevAPI;
using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures;

using MySql.Data.MySqlClient;

public class Repository : IRepository
{
    private string _connectionString;

    private static string SELECT_THERMOMETER_NAMES = "SELECT *" +
                                                     "FROM Thermometer";

    private static string SELECT_MEASUREMENTS_BY_THERMO = "SELECT m.id as MeasurementId," +
                                                "m.type_measurement as TypeMeasurement," +
                                                "m.value_measurement as ValueMeasurement," +
                                                "m.timestamp as Timestamp," +
                                                "a.gap_measurement as GapMeasurement" +
                                                "FROM measurements m LEFT JOIN alerts a ON m.id = a.id_measurement" +
                                                "WHERE m.id_thermometer = ?";

    public Repository(string connectionString)
    {
        _connectionString = connectionString;
    }

    // public ICollection<Measurement> FilterMeasurementsByType(ICollection<Measurement> measurements, string TypeMeasurementArg)
    // {
    //     return measurements.Where(m => m.TypeMeasurement == TypeMeasurementArg).ToList();
    // }

    public ISet<string> GetThermometerNames()
    {
        using MySqlConnection connection = new MySqlConnection(_connectionString);
        connection.Open();
        MySqlCommand command = new MySqlCommand(SELECT_THERMOMETER_NAMES, connection);
        MySqlDataReader reader = command.ExecuteReader();
        ISet<string> thermometerNames = new HashSet<string>();
        while (reader.Read())
        {
            thermometerNames.Add(reader.GetString(1));
        }
        return thermometerNames;
    }

    // Methode qui retourne une liste de mesures d'un thermomètre. Si une mesure n'a pas d'alerte, dans le record Measurement, gapMeasurement = null
    public List<Measurement> GetMeasurementsByThermometerName(string thermometerName)
    {
        var measurements = new List<Measurement>();
        using (MySqlConnection connection = new MySqlConnection(_connectionString))
        {
            connection.Open();
            MySqlCommand command = new MySqlCommand(SELECT_MEASUREMENTS_BY_THERMO, connection);
            command.Parameters.AddWithValue("id_thermometer", thermometerName);

            MySqlDataReader reader = command.ExecuteReader();
            while (reader.Read())
            {
                measurements.Add(new Measurement(reader.GetString(1), reader.GetString(2), reader.GetDateTime(3), reader.GetString(4)));
            }
        }

        return measurements;
    }
}
