using Stas.Monitor.Domains.RepositoriesInterfaces;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private readonly IMainView _mainWindow;
    private readonly ICollection<string> _thermometerNames;
    private readonly IThermometerViewModelCollection _thermometerViewModelCollection;

    public MainPresenter(IMainView view, ICollection<string> thermometerNames, IThermometerViewModelCollection thermometerViewModelCollection)
    {
        _mainWindow = view;
        _thermometerNames = thermometerNames;
        _thermometerViewModelCollection = thermometerViewModelCollection;
    }

    public void RefreshMainViewData()
    {
        _mainWindow.DataContextProvider = _thermometerViewModelCollection.CreateViewModels(_thermometerNames);
    }

    public void IncreaseTemperature(string thermoName)
    {
        //_repositoryContainer.CommandRepository.AddCommand(new Command {ThermometerName = thermoName});
    }
}
