using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IThermometerViewModelBuilder
{
    ThermometerViewModel CreateThermometerViewModel(string thermometerName);
}
