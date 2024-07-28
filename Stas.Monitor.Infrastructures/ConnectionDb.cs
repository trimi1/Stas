using System.Data.Common;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

public class ConnectionDb
{
    private DbConnection ?_conn;
    private readonly Configuration _configuration;
    private readonly string identityDb;
    private DbProviderFactory factory;

    public ConnectionDb(Configuration configuration, string identityDb, DbProviderFactory factory)
    {
        _configuration = configuration;
        this.identityDb = identityDb;
        this.factory = factory;

        ////TODO: A Deplacer pour les tests
        // connectionString = $"Data Source=database.sqlite;Version=3;";//TODO: à changer l'url pour la bd de test SQLLite
        // DbProviderFactories.RegisterFactory("System.Data.SQLite", SQLiteFactory.Instance);
        // factory = DbProviderFactories.GetFactory("System.Data.SQLite");
    }

    public DbConnection GetConnection()
    {
        try
        {
            DbProviderFactories.RegisterFactory(identityDb, factory);
            string connectionString = _configuration.GetConnectionString();
            factory = DbProviderFactories.GetFactory(identityDb);

            using (_conn = factory.CreateConnection())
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
}
