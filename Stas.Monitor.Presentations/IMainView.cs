using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayMeasurements(string measurementType, List<MeasurementViewModel> measurements);
  ISet<string> AvailableChoices { set; }
}
