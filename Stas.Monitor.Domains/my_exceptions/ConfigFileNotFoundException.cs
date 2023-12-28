namespace Stas.Monitor.Domains.my_exceptions;

public class ConfigFileNotFoundException : Exception
{
    public ConfigFileNotFoundException()
        : base("UTILISATEUR : monitor: configuration file not found")
    {
    }
}
