namespace Stas.Monitor.Domains.Exceptions;

public class ConfigFileNotFoundException : Exception
{
    public ConfigFileNotFoundException()
        : base("UTILISATEUR : monitor: configuration file not found")
    {
    }
}
