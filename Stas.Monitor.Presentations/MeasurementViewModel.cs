using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class MeasurementViewModel
{
    public string TypeMeasurement { get; set; }
    public string ValueMeasurement { get; set; }
    public string Timestamp { get; set; }
    public string GapMeasurement { get; set; }
}
