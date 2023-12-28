namespace Stas.Monitor.Domains.my_exceptions;

public class UnableToReadDataException : Exception
{
    public UnableToReadDataException()
        : base("UTILISATEUR : stas monitor : unable to read data")
    {
    }
}
