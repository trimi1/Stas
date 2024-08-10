using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Domains;

public interface IRepositoryContainer
{
    IMeasurementRepository MeasurementRepository { get; }

    IAlertRepository AlertRepository { get; }

    ICommandRepository CommandRepository { get; }
}
