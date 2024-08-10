using Stas.Monitor.Domains;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private IMainView _mainWindow;
    private IRepositoryContainer _repositoryContainer;
    private ICollection<string> _thermometersName;
    public MainPresenter(IMainView view, IRepositoryContainer repositoryContainer, ICollection<string> thermometersName)
    {
        _mainWindow = view;
        _repositoryContainer = repositoryContainer;
        _thermometersName = thermometersName;
    }

    private ThermometerCollectionViewModel GetThermometersViewModelCollection()
    {
        ICollection<ThermometerViewModel> viewModelCollection = new List<ThermometerViewModel>();

        foreach (var thermoName in _thermometersName)
        {
            ThermometerViewModel thermometerViewModel = new ThermometerViewModel();
            thermometerViewModel.Name = thermoName;
            var measurementViewModel = GetMeasurementViewModel(_repositoryContainer.MeasurementRepository.GetLastMeasurementsByThermometerName(thermoName));
            thermometerViewModel.Measurements = measurementViewModel;
            thermometerViewModel.Alerts = _repositoryContainer.AlertRepository.GetLastAlertsByThermometerName(thermoName);

            viewModelCollection.Add(thermometerViewModel);
        }

        ThermometerCollectionViewModel viewModel = new ThermometerCollectionViewModel();

        viewModel.Thermometers = viewModelCollection;
        return viewModel;
    }

    public ICollection<MeasurementViewModel> GetMeasurementViewModel(ICollection<Measurement> measurements)
    {
        ICollection<MeasurementViewModel> measurementViewModels = new List<MeasurementViewModel>();

        foreach (var measurement in measurements)
        {
            MeasurementViewModel measurementViewModel = new MeasurementViewModel();
            measurementViewModel.TypeMeasurement = measurement.TypeMeasurement;
            measurementViewModel.ValueMeasurement = measurement.ValueMeasurement;
            measurementViewModel.MeasurementDateTime = measurement.MeasurementDateTime;

            measurementViewModels.Add(measurementViewModel);
        }

        return measurementViewModels;
    }

    public void RefreshMainViewData()
    {
        _mainWindow.DataContextProvider = GetThermometersViewModelCollection();
    }

    public void IncreaseTemperature(string thermoName)
    {
        //_repositoryContainer.CommandRepository.AddCommand(new Command {ThermometerName = thermoName});
    }
}
