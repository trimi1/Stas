namespace Stas.Monitor.Presentations.ViewModels;

public class MeasurementViewModel
{
    public string TypeMeasurement { get; set; }

    public string ValueMeasurement { get; set; }

    public DateTime MeasurementDateTime { get; set; }

    public bool IsLinkedAlert { get; set; }

    public string ToString()
    {
        return $"{TypeMeasurement} {ValueMeasurement} {MeasurementDateTime} {IsLinkedAlert}";
    }
}
