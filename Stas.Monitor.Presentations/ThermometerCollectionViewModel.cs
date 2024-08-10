using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Presentations;

public class ThermometerCollectionViewModel
{
    public ICollection<ThermometerViewModel> Thermometers { get; set; }
}
