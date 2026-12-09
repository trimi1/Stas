using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface ICommandRepository
{
    void SaveChangeCommand(MeasurementChangeCommand measurementChangeCommand);
}
