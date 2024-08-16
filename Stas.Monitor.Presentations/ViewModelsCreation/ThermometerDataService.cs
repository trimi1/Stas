using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class ThermometerDataService : IThermometerDataService
{
    private readonly IMeasurementRepository _measurementRepository;
    private readonly IAlertRepository _alertRepository;

    public ThermometerDataService(IMeasurementRepository measurementRepository, IAlertRepository alertRepository)
    {
        _measurementRepository = measurementRepository;
        _alertRepository = alertRepository;
    }

    public ICollection<Measurement> GetMeasurements(string thermometerName)
    {
        return _measurementRepository.GetLastMeasurementsByThermometerName(thermometerName);
    }

    public ICollection<Alert> GetAlerts(string thermometerName)
    {
        return _alertRepository.GetLastAlertsByThermometerName(thermometerName);
    }
}
