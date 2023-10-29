using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
  private IMainView _view;

  public MainPresenter(IMainView view)
  {
    _view = view ?? throw new ArgumentNullException(nameof(view));
  }

  public void PresentThermometers(ISet<string> thermometerNames, Queue<Measurement> measurements, Queue<Alert> alerts)
  {
    _view.DisplayThermometer(thermometerNames);
  }
}