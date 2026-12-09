namespace Stas.Monitor.Domains.Exceptions;

public class MissingArgumentException : Exception
{
    public MissingArgumentException()
        : base("UTILISATEUR : monitor: missing configuration file argument")
    {
    }
}
