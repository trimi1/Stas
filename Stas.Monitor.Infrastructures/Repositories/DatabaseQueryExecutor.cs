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
