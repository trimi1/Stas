using System.Data.Common;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

public class ConnectionDb
{
    private readonly IConfiguration _configuration;
    private readonly string _identityDb;
    private DbConnection ?_conn;
    private DbProviderFactory _factory;

    public ConnectionDb(IConfiguration configuration, string identityDb, DbProviderFactory factory)
    {
        _configuration = configuration;
        _identityDb = identityDb;
        _factory = factory;

        ////TODO: A Deplacer pour les tests
        // connectionString = $"Data Source=database.sqlite;Version=3;";//TODO: à changer l'url pour la bd de test SQLLite
        // DbProviderFactories.RegisterFactory("System.Data.SQLite", SQLiteFactory.Instance);
        // factory = DbProviderFactories.GetFactory("System.Data.SQLite");
    }

    public DbConnection GetConnection()
    {
        try
        {
            DbProviderFactories.RegisterFactory(_identityDb, _factory);
            string connectionString = _configuration.GetConnectionString();
            _factory = DbProviderFactories.GetFactory(_identityDb);

            using (_conn = _factory.CreateConnection() ?? throw new WrongConnectionException())
            {
                _conn.ConnectionString = connectionString;
                _conn.Open();

                return _conn;
            }
        }
        catch (DbException)
        {
            throw new WrongConnectionException();
        }
    }

    // private void ThrowExceptionWrongConnection()
    // {
    //     if (_conn == null || _conn.State == System.Data.ConnectionState.Closed)
    //     {
    //         throw new WrongConnectionException();
    //     }
    // }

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
}
