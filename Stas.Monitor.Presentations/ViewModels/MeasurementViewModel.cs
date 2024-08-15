namespace Stas.Monitor.Presentations.ViewModels;

public class MeasurementViewModel
{
    public string TypeMeasurement { get; set; }
    public string ValueMeasurement { get; set; }
    public DateTime MeasurementDateTime { get; set; }

    public bool isLinkedAlert { get; set; }
}
