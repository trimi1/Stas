// using MySql.Data.MySqlClient;
// using Stas.Monitor.Domains;
// using System;
//
// public class DatabaseConnection
// {
//     private static DatabaseConnection _instance = null;
//     private MySqlConnection _connection;
//
//     private DatabaseConnection(Configuration configuration)
//     {
//         string connectionString = $"Server={configuration.DataConnexion[0]};User={configuration.DataConnexion[1]};Password={configuration.DataConnexion[2]};Port=3306;";
//         _connection = new MySqlConnection(connectionString);
//         _connection.Open();
//     }
//
//     public static DatabaseConnection GetInstance(Configuration configuration)
//     {
//         if (_instance == null)
//         {
//             _instance = new DatabaseConnection(configuration);
//         }
//         return _instance;
//     }
//
//     public MySqlConnection GetConnection()
//     {
//         return _connection;
//     }
// }
