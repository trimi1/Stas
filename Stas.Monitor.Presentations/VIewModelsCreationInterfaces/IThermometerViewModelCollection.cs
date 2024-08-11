using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IThermometerViewModelCollection
{
    ICollection<ThermometerViewModel> CreateViewModels(ICollection<string> thermometersName);
}
