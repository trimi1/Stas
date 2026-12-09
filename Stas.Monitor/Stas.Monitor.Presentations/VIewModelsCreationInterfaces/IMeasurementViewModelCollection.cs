using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IMeasurementViewModelCollection
{
    ICollection<MeasurementViewModel> CreateViewModels(ICollection<Measurement> measurements);
}
