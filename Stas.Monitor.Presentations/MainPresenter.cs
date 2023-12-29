using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private readonly Configuration _configuration;
    private IMainView _mainWindow;
    private IRepository _repository;
    private string _actualThermometerName;
    private CheckBoxState _checkBoxState;
    public MainPresenter(IMainView view, Configuration configuration, IRepository repository)
    {
        _mainWindow = view ?? throw new ArgumentNullException(nameof(view));
        _configuration = configuration ?? throw new ArgumentNullException(nameof(configuration));
        _repository = repository ?? throw new ArgumentNullException(nameof(repository));
        _mainWindow.AvailableChoices = _configuration.Thermometers; //Le présentateur communique à la vue les choix possibles
        _actualThermometerName = _configuration.Thermometers.First(); //Le présentateur choisit le premier thermomètre par défaut
        _mainWindow.ActOnSelectionChangedName += UpdateMeasurementByThermometerName;
        _mainWindow.ActOnSelectionChangedTemperatureCheckBox += (sender, type) =>
        {
            _checkBoxState.IsTemperatureChecked = !_checkBoxState.IsTemperatureChecked;
            GetAndDisplayMeasurementsForThermometer();
        };

        _mainWindow.ActOnSelectionChangedHumiditeCheckBox += (sender, type) =>
        {
            _checkBoxState.IsHumidityChecked = !_checkBoxState.IsHumidityChecked;
            GetAndDisplayMeasurementsForThermometer();
        };
        _mainWindow.ActOnSelectionChangedDuration += UpdateMeasurementsByDuration;
    }
    public void GetAndDisplayMeasurementsForThermometer(int durationInSeconds = 60)
    {
        _mainWindow.ClearItemsMeasurementsControl();

        var measurements = _repository.GetMeasurementsByThermometerName(_actualThermometerName);
        if (measurements.Count == 0)
        {
            throw new UnableToReadDataException();
        }

        var lastMeasurementTimestamp = DateTime.Parse(measurements.First().Timestamp);

        DisplayMeasurementsOfType("temperature", measurements, lastMeasurementTimestamp, durationInSeconds, _checkBoxState.IsTemperatureChecked);
        DisplayMeasurementsOfType("humidite", measurements, lastMeasurementTimestamp, durationInSeconds, _checkBoxState.IsHumidityChecked);
    }

    private void DisplayMeasurementsOfType(string measurementType, IList<Measurement> measurements, DateTime lastMeasurementTimestamp, int durationInSeconds, bool isCheckBoxChecked)
    {
        if ((measurementType == "temperature" && isCheckBoxChecked) ||
            (measurementType == "humidite" && isCheckBoxChecked))
        {
            return;
        }

        var measurementsOfType = FilterMeasurements(measurements, measurementType, lastMeasurementTimestamp, durationInSeconds)
            .Select(m => new MeasurementViewModel
            {
                TypeMeasurement = m.TypeMeasurement,
                ValueMeasurement = m.ValueMeasurement,
                Timestamp = m.Timestamp,
                GapMeasurement = m.GapMeasurement != null ? "Erreur : " + m.GapMeasurement : null
            })
            .ToList();

        _mainWindow.DisplayMeasurements(measurementType, measurementsOfType);
    }

    private IEnumerable<Measurement> FilterMeasurements(IList<Measurement> measurements, string measurementType, DateTime lastMeasurementTimestamp, int durationInSeconds)
    {
        return measurements
            .Where(m => m.TypeMeasurement == measurementType)
            .Where(m => (lastMeasurementTimestamp - DateTime.Parse(m.Timestamp)).TotalSeconds <= durationInSeconds);
    }

    private void UpdateMeasurementByThermometerName(object? sender, string name)
    {
        _actualThermometerName = name;
        GetAndDisplayMeasurementsForThermometer();
    }

    private void UpdateMeasurementsByDuration(object? sender, string duration)
    {
        int durationInSeconds;
        switch (duration)
        {
            case "30 secondes":
                durationInSeconds = 30;
                break;
            case "1 minute":
                durationInSeconds = 60;
                break;
            case "5 minutes":
                durationInSeconds = 300;
                break;
            default:
                throw new ArgumentException($"Durée non reconnue : {duration}");
        }

        GetAndDisplayMeasurementsForThermometer(durationInSeconds);
    }
}
