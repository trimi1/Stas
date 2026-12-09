using System.Data.Common;

namespace Stas.Monitor.Infrastructures.Repositories;

public interface ICommandParameterMapper
{
    void MapParameters(DbCommand command, object entity);
}
