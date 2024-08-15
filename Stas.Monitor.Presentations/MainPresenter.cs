using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations;

public class MainPresenter : IMainPresenter
{
    private readonly IMainView _mainWindow;
    private readonly ICollection<string> _thermometerNames;
    private readonly IThermometerViewModelCollection _thermometerViewModelCollection;
    private readonly IThermometerPresenter _thermometerPresenter;

    public MainPresenter(IMainView view, ICollection<string> thermometerNames, IThermometerViewModelCollection thermometerViewModelCollection, IThermometerPresenter thermometerPresenter)
    {
        _mainWindow = view;
        _thermometerNames = thermometerNames;
        _thermometerViewModelCollection = thermometerViewModelCollection;
        _thermometerPresenter = thermometerPresenter;
    }

    public void RefreshMainViewData()
    {
        //_mainWindow.DataContextProvider = _thermometerViewModelCollection.CreateViewModels(_thermometerNames);
        var thermometerViewmodelsCollection = _thermometerViewModelCollection.CreateViewModels(_thermometerNames);
        _mainWindow.ClearThermometerUserControls();
        foreach (var thermometerViewModel in thermometerViewmodelsCollection)
        {
            var thermometerUserControl = _mainWindow.CreateThermometerUserControl(thermometerViewModel);
            thermometerUserControl.TemperatureChangeRequested += _thermometerPresenter.OnTemperatureChangeRequested;
            thermometerUserControl.HumiditeChangeRequested += _thermometerPresenter.OnHumiditeChangeRequested;
            _mainWindow.AddThermometerUserControl(thermometerUserControl);
        }
    }
}
