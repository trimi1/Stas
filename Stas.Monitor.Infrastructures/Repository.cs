using MySqlX.XDevAPI;
using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures;

using MySql.Data.MySqlClient;

public class Repository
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
    //selectionné toutes les mesures d'un thermomètre en particulier
    private static string SELECT_MEASUREMENTS_FROM_THERMOMETER = "SELECT *" +
                                                                  "FROM Measurement " +
                                                                  "WHERE id_thermometer = (SELECT id " +
                                                                                          "FROM Thermometer " +
                                                                                          "WHERE name = @thermometerName)";
    //selectionné toutes les alertes d'un thermomètre en particulier
    private static string SELECT_ALERTS_FROM_THERMOMETER = "SELECT *" +
                                                            "FROM Alert " +
                                                            "WHERE id_measurement IN (SELECT id " +
                                                                                     "FROM Measurement " +
                                                                                     "WHERE id_thermometer = (SELECT id " +
                                                                                                             "FROM Thermometer " +
                                                                                                             "WHERE name = @thermometerName))";

    //mesures d'un thermo sans alertes
    private static string SELECT_MEASUREMENTS_WITHOUT_ALERTS_FROM_THERMO =
        "SELECT * FROM measurements WHERE id NOT IN (SELECT id_measurement FROM alerts) AND id_thermometer = (SELECT id FROM thermometers WHERE name = @thermometerName)";

    //mesures d'un thermo avec alertes
    private static string SELECT_MEASUREMENTS_WITH_ALERTS_FROM_THERMO =
        "SELECT * FROM measurements WHERE id IN (SELECT id_measurement FROM alerts) AND id_thermometer = (SELECT id FROM thermometers WHERE name = @thermometerName)";

    public Repository(string connectionString)
    {
        _connectionString = connectionString;
    }

    public ICollection<T> FilterMeasurementsByType<T>(ICollection<T> measurements, TypeMeasurement type) where T : Measurement
    {
        return measurements.Where(measurement => measurement.TypeMeasurement == type.ToString()).ToList();
    }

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

    // public Queue<Measurement> GetMeasurementsFromThermometer(string thermometerName)
    // {
    //     using MySqlConnection connection = new MySqlConnection(_connectionString);
    //     connection.Open();
    //     MySqlCommand command = new MySqlCommand(SELECT_MEASUREMENTS_FROM_THERMOMETER, connection);
    //     command.Parameters.AddWithValue("@thermometerName", thermometerName);
    //     MySqlDataReader reader = command.ExecuteReader();
    //     Queue<Measurement> measurements = new Queue<Measurement>();
    //     while (reader.Read())
    //     {
    //         measurements.Enqueue(new Measurement(reader.GetString(1), reader.GetDateTime(2), reader.GetString(3), reader.GetDouble(4)));
    //     }
    //     return measurements;
    // }


    public List<Measurement> GetMeasurementsWithoutAlerts()
    {
        List<Measurement> measurements = new List<Measurement>();

        using (MySqlConnection connection = new MySqlConnection(_connectionString))
        {
            connection.Open();
            MySqlCommand command = new MySqlCommand(SELECT_MEASUREMENTS_WITHOUT_ALERTS_FROM_THERMO, connection);
            MySqlDataReader reader = command.ExecuteReader();

            while (reader.Read())
            {
                measurements.Add(new Measurement(reader.GetString(1), reader.GetDateTime(2), reader.GetString(3), reader.GetDouble(4)));
            }
        }

        return measurements;
    }

    public List<Measurement> GetMeasurementsWithAlerts()
    {
        List<Measurement> measurements = new List<Measurement>();

        using (MySqlConnection connection = new MySqlConnection(_connectionString))
        {
            connection.Open();
            MySqlCommand command = new MySqlCommand(SELECT_MEASUREMENTS_WITH_ALERTS, connection);
            MySqlDataReader reader = command.ExecuteReader();

            while (reader.Read())
            {
                measurements.Add(new Measurement(reader.GetString(1), reader.GetDateTime(2), reader.GetString(3), reader.GetDouble(4)));
            }
        }

        return measurements;
    }
}
