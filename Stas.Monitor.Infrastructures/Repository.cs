using MySqlX.XDevAPI;
using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures;

using MySql.Data.MySqlClient;

public class Repository : IRepository
{
    private string _connectionString;

    /*BASE DE DONNEES :
     create table thermometers
(
    id   int auto_increment
        primary key,
    name varchar(40) not null,
    constraint thermometers_name_unique
        unique (name)
);

create table measurements
(
    id             int auto_increment
        primary key,
    type_measurement    varchar(40) not null,
    timestamp           datetime    not null,
    value_measurement   varchar(10)      not null,
    id_thermometer      int         not null,
    constraint measurements_thermometers_id_fk
        foreign key (id_thermometer) references thermometers (id)
            on update cascade on delete cascade
);

create table alerts
(
    id            int auto_increment
        primary key,
    gap_measurement           varchar(10)        not null,
    expected_measurement      varchar(10)        not null,
    type_label                varchar(40)   not null,
    id_measurement            int           not null,
    constraint alerts_measurement_id_fk
        foreign key (id_measurement) references measurements (id)
            on update cascade on delete cascade
);
    */

    private static string SELECT_THERMOMETER_NAMES = "SELECT *" +
                                                     "FROM Thermometer";

    //Séléctionner les mesures d'un thermomètre. Si une mesure n'a pas d'alerte, dans le record Measurement, gapMeasurement = null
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
