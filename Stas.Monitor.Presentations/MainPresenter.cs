using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private readonly Configuration _configuration;
    private IMainView _view;
    private IRepository _repository;
    public MainPresenter(IMainView view, Configuration configuration, IRepository repository)
    {
        _view = view ?? throw new ArgumentNullException(nameof(view));
        _configuration = configuration ?? throw new ArgumentNullException(nameof(configuration));
        _repository = repository ?? throw new ArgumentNullException(nameof(repository));
        _view.AvailableChoices = _configuration.Thermometers; //Le présentateur communique à la vue les choix possibles
    }
    public void PresentMeasurementsForThermometer(string thermometerName)
    {
        var measurements = _repository.GetMeasurementsByThermometerName(thermometerName);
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
            _view.DisplayMeasurements(measurementType, measurementsOfType);
        }
    }
}
