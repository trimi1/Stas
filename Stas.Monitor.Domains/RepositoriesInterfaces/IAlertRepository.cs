using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IAlertRepository
{
    ICollection<Alert> GetAlertsByMeasurementId(int measurementId);
}
