using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayMeasurements(string measurementType, IList<MeasurementViewModel> measurements);
  ISet<string> AvailableChoices { set; }

  event EventHandler<string> ActOnSelectionChangedName;

  event EventHandler ActOnSelectionChangedTemperatureCheckBox;

  event EventHandler ActOnSelectionChangedHumiditeCheckBox;

  event EventHandler<string> ActOnSelectionChangedDuration;

  void ClearItemsMeasurementsControl();

  void DisplayError(string errorMessage);
}
