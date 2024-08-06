using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Presentations;

public class ThermometerCollectionViewModel
{
    public ICollection<Thermometer> Thermometers { get; set; }
}
