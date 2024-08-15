namespace Stas.Monitor.Presentations.ViewModels;

public class MeasurementViewModel
{
    public string TypeMeasurement { get; set; }

    public string ValueMeasurement { get; set; }

    public DateTime MeasurementDateTime { get; set; }

    public bool IsLinkedAlert { get; set; }

    public string GetEverything()
    {
        return $"{TypeMeasurement} {ValueMeasurement} {MeasurementDateTime} {IsLinkedAlert}";
    }
}
