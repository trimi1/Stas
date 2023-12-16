using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private readonly Configuration _configuration;
    private IMainView _view;
    public MainPresenter(IMainView view, Configuration configuration)
    {
        _view = view ?? throw new ArgumentNullException(nameof(view));
        _configuration = configuration ?? throw new ArgumentNullException(nameof(configuration));
        _view.AvailableChoices = _configuration.Thermometers; //Le présentateur communique à la vue les choix possibles
    }
    public void PresentThermometers(ISet<string> thermometerNames, Queue<Measurement> measurements, Queue<Alert> alerts)
    {
        Queue<string> measurementsString = new Queue<string>(measurements.Select(m => m.ToString()));
        Queue<string> alertsString = new Queue<string>(alerts.Select(a => a.ToString()));
        _view.DisplayThermometerMeasurements(thermometerNames, measurementsString, alertsString);
    }
}
