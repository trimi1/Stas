namespace Stas.Monitor.Domains.Exceptions;

public class MissingSectionException : Exception
{
    public MissingSectionException()
        : base("UTILISATEUR : monitor : missing required section thermometers")
    {
    }
}
