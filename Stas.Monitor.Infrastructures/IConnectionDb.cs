using System.Data.Common;

namespace Stas.Monitor.Infrastructures;

public interface IConnectionDb
{
    DbConnection GetConnection();

    void CloseConnection();
}
