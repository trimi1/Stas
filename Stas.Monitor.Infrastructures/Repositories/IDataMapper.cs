using System.Data.Common;

namespace Stas.Monitor.Infrastructures.Repositories;

public interface IDataMapper
{
    void MapParameters(DbCommand command, object entity);
}
