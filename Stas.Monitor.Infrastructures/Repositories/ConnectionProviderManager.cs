using System.Data.Common;
using MySql.Data.MySqlClient;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Infrastructures.Exceptions;

namespace Stas.Monitor.Infrastructures.Repositories;

public class ConnectionProviderManager : IConnectionProviderManager
{
    private readonly string _connectionString;
    private DbProviderFactory _factory;

    public ConnectionProviderManager(string connectionString, string providerName)
    {
        try
        {
            DbProviderFactories.RegisterFactory(providerName, MySqlClientFactory.Instance);// Enregistrer la fabrique de connexion

            _connectionString = connectionString;// Chaîne de connexion MySQL

            _factory = DbProviderFactories.GetFactory(providerName);// Récupération d'une instance de la factory
        }
        catch (ArgumentException ex)
        {
            throw new ProviderNotFoundException($"Unable to load prodiver {providerName}", ex);
        }
    }

    public DbConnection OpenConnection()
    {
        try
        {
            var connection = _factory.CreateConnection();
            connection.ConnectionString = _connectionString;
            connection.Open();
            return connection;
        }
        catch (Exception e)
        {
            throw new WrongConnectionException("UTILISATEUR : stas monitor : unable to connect to the database", e);
        }
    }
}
