using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IMeasurementRepository
{
    ICollection<Measurement> GetLatestMeasurementsByThermometerName(string thermometerName);
}
