using System.Data.Common;
using System.Data.SqlClient;
using System.Data.SQLite;
using MySql.Data.MySqlClient;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

public class ConnectionDb
{
    private DbConnection _conn;
    private readonly Configuration _configuration;

    public ConnectionDb(Configuration configuration, bool boolean)
    {
        DbProviderFactory factory = null;
        string connectionString = "";
        _configuration = configuration;
        try
        {
            if (boolean)
            {
                DbProviderFactories.RegisterFactory("MySql.Data.MySqlClient", MySqlClientFactory.Instance);// Enregistrer la fabrique de connexion
                connectionString = GetConnectionString();// Chaîne de connexion MySQL
                factory = DbProviderFactories.GetFactory("MySql.Data.MySqlClient");// Récupération d'une instance de la factory
            }
            else
            {
                connectionString = $"Data Source=database.sqlite;Version=3;";//TODO: à changer l'url pour la bd de test SQLLite
                DbProviderFactories.RegisterFactory("System.Data.SQLite", SQLiteFactory.Instance);
                factory = DbProviderFactories.GetFactory("System.Data.SQLite");
            }

            _conn = factory.CreateConnection();
            _conn.ConnectionString = connectionString;
            _conn.Open();
            ThrowExceptionWrongConnection();
        }
        catch (DbException)
        {
            throw new WrongConnectionException();
        }
    }

    public DbConnection GetConnection()
    {
        try
        {
            if (_conn == null || _conn.State == System.Data.ConnectionState.Closed)
            {
                _conn = new MySqlConnection(GetConnectionString());
                _conn.Open();
            }
        }
        catch (DbException)
        {
            throw new WrongConnectionException();
        }

        return _conn;
    }

    private void ThrowExceptionWrongConnection()
    {
        if (_conn == null || _conn.State == System.Data.ConnectionState.Closed)
        {
            throw new WrongConnectionException();
        }
    }

    public void CloseConnection()
    {
        try
        {
            if (_conn != null && _conn.State != System.Data.ConnectionState.Closed)
            {
                _conn.Close();
            }
        }
        catch (DbException)
        {
            throw new WrongConnectionException();
        }
    }

    private string GetConnectionString()
    {
        return $"Server={_configuration.DataConnexion[0]};Port={_configuration.DataConnexion[1]};Database={_configuration.DataConnexion[2]};User Id={_configuration.DataConnexion[2]};Password={_configuration.DataConnexion[3]};";
    }
}
