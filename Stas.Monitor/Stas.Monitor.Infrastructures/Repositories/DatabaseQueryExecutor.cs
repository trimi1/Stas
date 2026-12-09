using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;

namespace Stas.Monitor.Infrastructures.Repositories;

public class DatabaseQueryExecutor : IDatabaseQueryExecutor
{
    private readonly IConnectionProviderManager _connectionProviderManager;
    private readonly ICommandParameterMapper _commandParameterMapper;

    public DatabaseQueryExecutor(IConnectionProviderManager connectionProviderManager, ICommandParameterMapper commandParameterMapper)
    {
        _connectionProviderManager = connectionProviderManager;
        _commandParameterMapper = commandParameterMapper;
    }

    /**
    * ExecuteQuery permet d'executer une requete SQL et de retourner une liste d'objet
    *
    * @param commandText : la requete SQL
    * @param parameters : les parametres de la requete
    * @param mapFunction : la fonction de mapping
    *
    * @return ICollection<T> : la liste d'objet
    */
    public ICollection<T> ExecuteQuery<T>(string commandText, object parameters, Func<DbDataReader, T> mapFunction)
    {
        try
        {
            using (var connection = _connectionProviderManager.OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = commandText;
                    _commandParameterMapper.MapParameters(command, parameters);

                    using (var reader = command.ExecuteReader())
                    {
                        var results = new List<T>();
                        while (reader.Read())
                        {
                            results.Add(mapFunction(reader));
                        }

                        return results;
                    }
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }

    /**
     * ExecuteScalarQuery permet d'executer une requete SQL et de retourner un objet
     *
     * @param commandText : la requete SQL
     * @param parameters : les parametres de la requete
     *
     * @return T : l'objet
     */
    public T ExecuteScalarQuery<T>(string commandText, object parameters)
    {
        try
        {
            using (var connection = _connectionProviderManager.OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = commandText;
                    _commandParameterMapper.MapParameters(command, parameters);
                    var result = command.ExecuteScalar();
                    if (result == null || result == DBNull.Value)
                    {
                        throw new InvalidOperationException("Query returned null or DBNull");
                    }

                    return (T)Convert.ChangeType(result, typeof(T));
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }

    /**
     * ExecuteDataModification permet d'executer une requete SQL de modification de donnees
     *
     * @param commandText : la requete SQL
     * @param parameters : les parametres de la requete
     */
    public void ExecuteDataModification(string commandText, object parameters)
    {
        try
        {
            using (var connection = _connectionProviderManager.OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = commandText;
                    _commandParameterMapper.MapParameters(command, parameters);

                    command.ExecuteNonQuery();
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToSaveDataException("UTILISATEUR : stas monitor : unable to save data", e);
        }
    }
}
