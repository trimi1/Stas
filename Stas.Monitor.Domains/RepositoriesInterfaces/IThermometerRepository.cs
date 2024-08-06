using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.RepositoriesInterfaces;

public interface IThermometerRepository
{
    ICollection<string> GetThermometers();
}
