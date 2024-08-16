using Stas.Monitor.Domains.ModelsInterfaces;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public interface IIniFileProcessor
{
    void AddIniToConfiguration(string filePath, IConfiguration config);
}
