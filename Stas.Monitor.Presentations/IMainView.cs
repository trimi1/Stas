using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayThermometerMeasurements(ISet<string> thermometerNames, Queue<string> measurements, Queue<string> alerts);
  ISet<string> AvailableChoices { set; }
}
