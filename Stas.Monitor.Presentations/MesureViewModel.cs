using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MesureViewModel {
  private string _name;
  private DateTime _time;
  private string _unit;
  private double _temperature;

  public MesureViewModel(Measurement mesure)
  {
    _name = mesure.Name;
    _time = mesure.Time;
    _unit = mesure.Unit;
    _temperature = mesure.Temperature;
  }

  public string Temperature => _temperature + _unit;
  public string Label => _name + _time.ToString();
}