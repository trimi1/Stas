namespace Stas.Monitor.Domains.Exceptions;

public class ProviderNotFoundException : Exception
{
    public ProviderNotFoundException(string s, Exception argumentException)
        : base(s, argumentException)
    {
    }
}
