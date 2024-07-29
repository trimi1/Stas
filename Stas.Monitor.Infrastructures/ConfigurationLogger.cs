using Serilog;

namespace Stas.Monitor.Infrastructures;

public class ConfigurationLogger : IConfigurationLogger
{
    public void LogError(Exception e, string message, string errorMessage)
    {
        Log.Error(e, message, errorMessage);
    }
}
