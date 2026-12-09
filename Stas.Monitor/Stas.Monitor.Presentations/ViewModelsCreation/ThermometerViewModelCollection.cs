using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class ThermometerViewModelCollection : IViewModelFactory<ThermometerViewModel, string>, IThermometerViewModelCollection
{
    private readonly IThermometerViewModelBuilder _thermometerViewModelBuilder;

    public ThermometerViewModelCollection(IThermometerViewModelBuilder thermometerViewModelBuilder)
    {
        _thermometerViewModelBuilder = thermometerViewModelBuilder;
    }

    public ICollection<ThermometerViewModel> CreateViewModels(ICollection<string> thermometersName)
    {
        var viewModelCollection = new List<ThermometerViewModel>();

        foreach (var thermometerName in thermometersName)
        {
            viewModelCollection.Add(_thermometerViewModelBuilder.CreateThermometerViewModel(thermometerName));
        }

        return viewModelCollection;
    }
}
