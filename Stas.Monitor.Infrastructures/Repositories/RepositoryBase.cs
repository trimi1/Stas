using System.Data.Common;
using MySql.Data.MySqlClient;
using Stas.Monitor.Domains.Exceptions;

namespace Stas.Monitor.Infrastructures.Repositories;

public abstract class RepositoryBase
{
    private readonly string _connectionString;
    private DbProviderFactory _factory;

    public RepositoryBase(string connectionString, string providerName)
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

    protected DbConnection OpenConnection()
    {
        var connection = _factory.CreateConnection();
        connection.ConnectionString = _connectionString;
        connection.Open();
        return connection;
    }
}
