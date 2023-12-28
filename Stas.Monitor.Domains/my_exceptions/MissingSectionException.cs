namespace Stas.Monitor.Domains.my_exceptions;

public class MissingSectionException : Exception
{
    public MissingSectionException()
        : base("UTILISATEUR : monitor : missing required section thermometers")
    {
    }
}
