using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private IMainView _mainWindow;
    private string _actualThermometerName;
    private int _duration;
    private IDisplayMeasurementsManager _displayMeasurementsManager;
    private IGetAndDisplayManager _getAndDisplayManager;
    public MainPresenter(IGetAndDisplayManager getAndDisplayManager, IMainView view, ISet<string> thermometers, string firstNameThermo, IDisplayMeasurementsManager displayMeasurementsManager)
    {
        _getAndDisplayManager = getAndDisplayManager;
        _duration = 60;
        _mainWindow = view;
        _displayMeasurementsManager = displayMeasurementsManager;
        _mainWindow.AvailableChoices = thermometers; //Le présentateur communique à la vue les choix possibles
        _actualThermometerName = firstNameThermo; //Le présentateur choisit le premier thermomètre par défaut
        _mainWindow.ActOnSelectionChangedName += UpdateMeasurementByThermometerName;
        _mainWindow.ActOnSelectionChangedDuration += UpdateMeasurementsByDuration;
    }

    public void GetAndDisplayMeasurementsForThermometer()
    {
        _mainWindow.ClearItemsMeasurementsControl();

        var measurements = _getAndDisplayManager.GetAndDisplayMeasurementsForThermometer(_actualThermometerName);

        var lastMeasurementTimestamp = _getAndDisplayManager.GetLastMeasurementTimestamp(measurements);

        DisplayMeasurementsOfType("temperature", measurements, lastMeasurementTimestamp, _duration);
        DisplayMeasurementsOfType("humidite", measurements, lastMeasurementTimestamp, _duration);
    }

    private void DisplayMeasurementsOfType(string measurementType, IList<Measurement> measurements, DateTime lastMeasurementTimestamp, int durationInSeconds)
    {
        var measurementsOfType = _displayMeasurementsManager.GetFilteredMeasurementsViewModel(measurements, measurementType, lastMeasurementTimestamp, durationInSeconds);

        _mainWindow.DisplayMeasurements(measurementType, measurementsOfType);
    }

    private void UpdateMeasurementByThermometerName(object? sender, string name)
    {
        _actualThermometerName = name;
        GetAndDisplayMeasurementsForThermometer();
    }

    private void UpdateMeasurementsByDuration(object? sender, string duration)
    {
        _duration = _displayMeasurementsManager.UpdateMeasurementsByDuration(duration);
        GetAndDisplayMeasurementsForThermometer();
    }
}
