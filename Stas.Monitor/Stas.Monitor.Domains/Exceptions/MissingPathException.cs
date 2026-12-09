namespace Stas.Monitor.Domains.Exceptions;

public class MissingPathException : Exception
{
    public MissingPathException() : base("UTILISATEUR : monitor: missing required properties measurements file path")
    {
    }
}
