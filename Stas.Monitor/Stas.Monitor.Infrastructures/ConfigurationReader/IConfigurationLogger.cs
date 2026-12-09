namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public interface IConfigurationLogger
{
    void LogError(Exception e, string message, string errorMessage);
}
