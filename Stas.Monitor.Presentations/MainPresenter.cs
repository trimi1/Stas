using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private readonly Configuration _configuration;
    private IMainView _mainWindow;
    private IRepository _repository;
    private string _actualThermometerName;
    public MainPresenter(IMainView view, Configuration configuration, IRepository repository)
    {
        _mainWindow = view ?? throw new ArgumentNullException(nameof(view));
        _configuration = configuration ?? throw new ArgumentNullException(nameof(configuration));
        _repository = repository ?? throw new ArgumentNullException(nameof(repository));
        _mainWindow.AvailableChoices = _configuration.Thermometers; //Le présentateur communique à la vue les choix possibles
        _actualThermometerName = _configuration.Thermometers.First(); //Le présentateur choisit le premier thermomètre par défaut
        _mainWindow.ActOnSelectionChangedName += UpdateMeasurementByThermometerName;
    }
    public void GetAndDisplayMeasurementsForThermometer()
    {
        _mainWindow.ClearItemsMeasurementsControl();
        var measurements = _repository.GetMeasurementsByThermometerName(_actualThermometerName);
        if (measurements.Count == 0)
        {
            throw new UnableToReadDataException();
        }
        foreach (var measurementType in measurements.Select(m => m.TypeMeasurement).Distinct())
        {
            var measurementsOfType = measurements
                .Where(m => m.TypeMeasurement == measurementType)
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
    }

    private void UpdateMeasurementByThermometerName(object? sender, string name)
    {
        _actualThermometerName = name;
        GetAndDisplayMeasurementsForThermometer();
    }
}
