namespace Stas.Monitor.Infrastructures;

public interface IConfigurationLogger
{
    void LogError(Exception e, string message, string errorMessage);
}
