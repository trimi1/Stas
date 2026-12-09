using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public interface IThermometerDataService
{
    ICollection<Measurement> GetMeasurements(string thermometerName);

    ICollection<Alert> GetAlerts(string thermometerName);
}
