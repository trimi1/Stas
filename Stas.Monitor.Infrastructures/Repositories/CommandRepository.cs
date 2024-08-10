using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class CommandRepository : RepositoryBase, ICommandRepository
{
    public CommandRepository(string connectionString, string providerName) : base(connectionString, providerName)
    {
    }

    public void SaveIncreaseTemperatureCommand(Command command)
    {
        // TypeCommand = "temperature", IsIncrease = true
         Console.WriteLine("save - increase of temperature");
    }
}
