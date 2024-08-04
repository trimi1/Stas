namespace Stas.Monitor.Domains.Exceptions;

public class UnableToReadDataException : Exception
{
    public UnableToReadDataException(string s, Exception argumentException)
    : base(s, argumentException)
    {
    }
}
