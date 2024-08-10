using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Domains;

public class RepositoryContainer : IRepositoryContainer
{
    public IMeasurementRepository MeasurementRepository { get; }

    public IAlertRepository AlertRepository { get; }

    public ICommandRepository CommandRepository { get; }

    public RepositoryContainer(
        IMeasurementRepository measurementRepository,
        IAlertRepository alertRepository,
        ICommandRepository commandRepository)
    {
        MeasurementRepository = measurementRepository;
        AlertRepository = alertRepository;
        CommandRepository = commandRepository;
    }

    public IMeasurementRepository GetMeasurementRepository() => MeasurementRepository;

    public IAlertRepository GetAlertRepository() => AlertRepository;

    public ICommandRepository GetCommandRepository() => CommandRepository;
}
