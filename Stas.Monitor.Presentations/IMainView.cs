using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayMeasurements(string measurementType, List<MeasurementViewModel> measurements);
  ISet<string> AvailableChoices { set; }

  event EventHandler<string> ActOnSelectionChangedName;

  event EventHandler<EventArgs> ActOnSelectionChangedTemperatureCheckBox;

  event EventHandler<EventArgs> ActOnSelectionChangedHumiditeCheckBox;

  event EventHandler<string> ActOnSelectionChangedDuration;

  void ClearItemsMeasurementsControl();

  void DisplayError(string errorMessage);
}
