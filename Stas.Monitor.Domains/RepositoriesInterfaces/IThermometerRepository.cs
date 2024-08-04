using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IThermometerRepository
{
    ICollection<Thermometer> GetThermometers(ICollection<Measurement> measurements, ICollection<Alert> alerts);
}
