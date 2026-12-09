namespace Stas.Monitor.Infrastructures.Exceptions;

public class WrongConnectionException : Exception
{
    public WrongConnectionException(string s, Exception argumentException)
        : base(s, argumentException)
    {
    }
}
