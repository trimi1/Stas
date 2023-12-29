using System.Data;
using System.Data.Common;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

using MySql.Data.MySqlClient;

public class Repository : IRepository
{
    private ConnectionDb _connectionDb;

    private static readonly string SelectThermometerNames = "SELECT *" +
                                                            "FROM thermometers";

    // private static readonly string SelectThermometerName = "SELECT *" +
    //                                                         "FROM thermometers " +
    //                                                         "WHERE name = ?";

    private static readonly string SelectMeasurementsByThermo = "SELECT m.id as MeasurementId," +
                                                                "m.type_measurement as TypeMeasurement," +
                                                                "m.value_measurement as ValueMeasurement," +
                                                                "CONCAT(ELT(WEEKDAY(m.timestamp) + 1, 'Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'), ' ', DATE_FORMAT(m.timestamp, '%d %M %Y %T')) as Timestamp," +
                                                                "a.gap_measurement as GapMeasurement " +
                                                                "FROM measurements m LEFT JOIN alerts a ON m.id = a.id_measurement " +
                                                                "WHERE m.id_thermometer = (SELECT id FROM thermometers WHERE name = ?) " +
                                                                "ORDER BY m.timestamp DESC";

    public Repository(ConnectionDb connectionDb)
    {
        _connectionDb = connectionDb;
    }

    public ISet<string> GetThermometerNames()
    {
        ISet<string> thermometerNames = new HashSet<string>();
        try
        {
            using DbConnection connection = _connectionDb.GetConnection();
            using var command = connection.CreateCommand();
            command.CommandText = SelectThermometerNames;

            using var reader = command.ExecuteReader();
            while (reader.Read())
            {
                thermometerNames.Add(reader.GetString(1));
            }
        }
        catch (Exception e) when (e is MySqlException || e is IOException)
        {
            throw new UnableToReadDataException();
        }
        return thermometerNames;
    }

    public IList<Measurement> GetMeasurementsByThermometerName(string thermometerName)
    {
        var measurements = new List<Measurement>();
        try
        {
            using DbConnection connection = _connectionDb.GetConnection();
            using var command = connection.CreateCommand();
            command.CommandText = SelectMeasurementsByThermo;
            DbParameter parameter = command.CreateParameter();
            parameter.ParameterName = "@thermometerName";
            parameter.Value = thermometerName;
            parameter.DbType = DbType.String;
            command.Parameters.Add(parameter);

            using var reader = command.ExecuteReader();
            while (reader.Read())
            {
                // var timestampString = reader.GetString(3);
                // DateTime timestamp;
                // if (DateTime.TryParse(timestampString, out timestamp))
                // {
                    var gapMeasurement = reader.IsDBNull(4) ? null : reader.GetString(4);
                    measurements.Add(new Measurement(reader.GetString(1),  reader.GetString(3), reader.GetString(2), gapMeasurement));
                // }
            }
        }
        catch (Exception e) when (e is MySqlException || e is IOException)
        {
            throw new UnableToReadDataException();
        }
        return measurements;
    }
}
