using System.Data.SqlClient;
using MySql.Data.MySqlClient;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

public class ConnectionDb
{
    private MySqlConnection _conn;
    private readonly Configuration _configuration;

    public ConnectionDb(Configuration configuration)
    {
        _configuration = configuration;
        try
        {
            _conn = new MySqlConnection(GetConnectionString());
            _conn.Open();
            ThrowExceptionWrongConnection();
        }
        catch (MySqlException)
        {
            throw new WrongConnectionException();
        }
    }

    public MySqlConnection GetConnection()
    {
        try
        {
            if (_conn == null || _conn.State == System.Data.ConnectionState.Closed)
            {
                _conn = new MySqlConnection(GetConnectionString());
                _conn.Open();
            }
        }
        catch (MySqlException)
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
        catch (MySqlException)
        {
            throw new WrongConnectionException();
        }
    }

    private string GetConnectionString()
    {
        return $"Server={_configuration.DataConnexion[0]};User Id={_configuration.DataConnexion[1]};Password={_configuration.DataConnexion[2]};Port={_configuration.DataConnexion[3]};)";
    }
}
