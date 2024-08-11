using Stas.Monitor.Domains.RepositoriesInterfaces;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class ThermometerViewModelBuilder : IThermometerViewModelBuilder
{
    private readonly IMeasurementRepository _measurementRepository;
    private readonly IAlertRepository _alertRepository;
    private readonly IMeasurementViewModelCollection _measurementViewModelCollection;
    private readonly IAlertViewModelCollection _alertViewModelCollection;

    public ThermometerViewModelBuilder(IMeasurementRepository measurementRepository, IAlertRepository alertRepository, IMeasurementViewModelCollection measurementViewModelCollection, IAlertViewModelCollection alertViewModelCollection)
    {
        _measurementRepository = measurementRepository;
        _alertRepository = alertRepository;
        _measurementViewModelCollection = measurementViewModelCollection;
        _alertViewModelCollection = alertViewModelCollection;
    }

    public ThermometerViewModel CreateThermometerViewModel(string thermometerName)
    {
        var measurementsViewModels = _measurementViewModelCollection.CreateViewModels(_measurementRepository.GetLastMeasurementsByThermometerName(thermometerName));
        var alertsViewModels = _alertViewModelCollection.CreateViewModels(_alertRepository.GetLastAlertsByThermometerName(thermometerName));
        var thermometerViewModel = new ThermometerViewModel
        {
            Name = thermometerName,
            Measurements = measurementsViewModels,
            Alerts = alertsViewModels
        };
        return thermometerViewModel;
    }
}
