namespace Stas.Monitor.Presentations;

public class MainPresenter
{
  private IMainView _view;

  public MainPresenter(IMainView view)
  {
    _view = view ?? throw new ArgumentNullException(nameof(view));
  }

  public void PresentThermometers(ISet<string> thermometerNames)
  {
    _view.DisplayThermometerNames(thermometerNames);
  }
}