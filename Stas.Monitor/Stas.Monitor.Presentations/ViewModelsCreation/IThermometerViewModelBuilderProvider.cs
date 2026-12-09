using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public interface IThermometerViewModelBuilderProvider
{
    ICollection<MeasurementViewModel> CreateMeasurementViewModels(ICollection<Measurement> measurements);

    ICollection<AlertViewModel> CreateAlertViewModels(ICollection<Alert> alerts);
}
