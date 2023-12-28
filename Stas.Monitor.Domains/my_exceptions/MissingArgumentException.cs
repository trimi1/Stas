namespace Stas.Monitor.Domains.my_exceptions;

public class MissingArgumentException : Exception
{
    public MissingArgumentException()
        : base("UTILISATEUR : monitor: missing configuration file argument")
    {
    }
}
