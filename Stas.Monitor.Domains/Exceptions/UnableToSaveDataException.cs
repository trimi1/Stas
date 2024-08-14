namespace Stas.Monitor.Domains.Exceptions;

public class UnableToSaveDataException : Exception
{
    public UnableToSaveDataException(string s, Exception argumentException)
    : base(s, argumentException)
    {
    }
}
