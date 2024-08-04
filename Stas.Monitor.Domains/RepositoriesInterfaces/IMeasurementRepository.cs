using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IMeasurementRepository
{
    Measurement GetLatestMeasurementByThermometerName(string thermometerName);
}
