using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IAlertRepository : IRepository
{
    ICollection<Alert> GetAlertsByMeasurementId(int measurementId);
}
