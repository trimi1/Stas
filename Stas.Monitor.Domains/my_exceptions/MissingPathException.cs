namespace Stas.Monitor.Domains.my_exceptions;

public class MissingPathException : Exception
{
    public MissingPathException() : base("UTILISATEUR : monitor: missing required properties measurements file path")
    {
    }
}
