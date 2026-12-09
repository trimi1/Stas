using System.Data.Common;

namespace Stas.Monitor.Infrastructures.Repositories;

public interface IConnectionProviderManager
{
    DbConnection OpenConnection();
}
