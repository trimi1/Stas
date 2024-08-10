using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations;

public class ThermometerViewModel
{
    public string Name { get; set; }
    public ICollection<MeasurementViewModel> Measurements { get; set; }
    public ICollection<Alert> Alerts { get; set; }
}
