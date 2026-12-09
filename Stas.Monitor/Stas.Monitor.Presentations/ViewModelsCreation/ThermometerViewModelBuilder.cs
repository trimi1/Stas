using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

/**
 * <summary>
 *  Cette classe permet de construire un ThermometerViewModel à partir d'un nom de thermomètre.
 * </summary>
 */
public class ThermometerViewModelBuilder : IThermometerViewModelBuilder
{
    private readonly IThermometerDataService _thermometerDataService;
    private readonly IThermometerViewModelBuilderProvider _thermometerViewModelBuilderProvider;

    public ThermometerViewModelBuilder(IThermometerDataService thermometerDataService, IThermometerViewModelBuilderProvider thermometerViewModelBuilderProvider)
    {
        _thermometerDataService = thermometerDataService;
        _thermometerViewModelBuilderProvider = thermometerViewModelBuilderProvider;
    }

    public ThermometerViewModel CreateThermometerViewModel(string thermometerName)
    {
        var measurements = _thermometerDataService.GetMeasurements(thermometerName);
        var alerts = _thermometerDataService.GetAlerts(thermometerName);

        var measurementsViewModels = _thermometerViewModelBuilderProvider.CreateMeasurementViewModels(measurements);
        var alertsViewModels = _thermometerViewModelBuilderProvider.CreateAlertViewModels(alerts);
        var thermometerViewModel = new ThermometerViewModel
        {
            Name = thermometerName,
            Measurements = measurementsViewModels,
            Alerts = alertsViewModels
        };
        return thermometerViewModel;
    }
}
