using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class ThermometerViewModelBuilderProvider : IThermometerViewModelBuilderProvider
{
    private readonly IMeasurementViewModelCollection _measurementViewModelCollection;
    private readonly IAlertViewModelCollection _alertViewModelCollection;

    public ThermometerViewModelBuilderProvider(IMeasurementViewModelCollection measurementViewModelCollection, IAlertViewModelCollection alertViewModelCollection)
    {
        _measurementViewModelCollection = measurementViewModelCollection;
        _alertViewModelCollection = alertViewModelCollection;
    }

    public ICollection<MeasurementViewModel> CreateMeasurementViewModels(ICollection<Measurement> measurements)
    {
        return _measurementViewModelCollection.CreateViewModels(measurements);
    }

    public ICollection<AlertViewModel> CreateAlertViewModels(ICollection<Alert> alerts)
    {
        return _alertViewModelCollection.CreateViewModels(alerts);
    }
}
