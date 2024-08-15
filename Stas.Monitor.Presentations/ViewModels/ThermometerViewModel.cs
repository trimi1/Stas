namespace Stas.Monitor.Presentations.ViewModels;

public class ThermometerViewModel
{
    public string Name { get; set; }

    public ICollection<MeasurementViewModel> Measurements { get; set; }

    public ICollection<AlertViewModel> Alerts { get; set; }

    public string GetEverything()
    {
        return $"{Name} {Measurements.Count} {Alerts.Count}";
    }
}
