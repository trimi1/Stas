using System.Data.Common;

namespace Stas.Monitor.Infrastructures.Repositories;

public interface IDatabaseQueryExecutor
{
    ICollection<T> ExecuteQuery<T>(string commandText, object parameters, Func<DbDataReader, T> mapFunction);

    T ExecuteScalarQuery<T>(string commandText, object parameters);

    void ExecuteDataModification(string commandText, object parameters);
}
