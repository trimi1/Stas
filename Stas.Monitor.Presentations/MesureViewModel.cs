using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MesureViewModel {
  private string _name;
  private DateTime _timestamp;
  private string _value_measurement;

  public MesureViewModel(Measurement mesure)
  {
    _name = mesure.Name;
    _timestamp = mesure.timestamp;
    _value_measurement = mesure.value_measurement;
  }

  public string Mesure => _value_measurement;
  public string Label => _name + _timestamp.ToString();
}
