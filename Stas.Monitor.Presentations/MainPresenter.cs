using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations;

public class MainPresenter : IMainPresenter
{
    private readonly IMainView _mainWindow;
    private readonly ICollection<string> _thermometerNames;
    private readonly IThermometerViewModelCollection _thermometerViewModelCollection;
    private readonly ICommandRepository _commandRepository;

    public MainPresenter(IMainView view, ICollection<string> thermometerNames, IThermometerViewModelCollection thermometerViewModelCollection, ICommandRepository commandRepository)
    {
        _mainWindow = view;
        _thermometerNames = thermometerNames;
        _thermometerViewModelCollection = thermometerViewModelCollection;
        _commandRepository = commandRepository;
    }

    public void RefreshMainViewData()
    {
        //_mainWindow.DataContextProvider = _thermometerViewModelCollection.CreateViewModels(_thermometerNames);
        var thermometerViewmodelsCollection = _thermometerViewModelCollection.CreateViewModels(_thermometerNames);
        _mainWindow.ClearThermometerUserControls();
        foreach (var thermometerViewModel in thermometerViewmodelsCollection)
        {
            var thermometerUserControl = _mainWindow.CreateThermometerUserControl(thermometerViewModel);
            var thermoPresenter = new ThermometerPresenter(_commandRepository);
            thermometerUserControl.TemperatureChangeRequested += thermoPresenter.OnTemperatureChangeRequested;
            thermometerUserControl.HumiditeChangeRequested += thermoPresenter.OnHumiditeChangeRequested;
            _mainWindow.AddThermometerUserControl(thermometerUserControl);
        }
    }
}
