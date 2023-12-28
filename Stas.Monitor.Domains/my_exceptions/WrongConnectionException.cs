namespace Stas.Monitor.Domains.my_exceptions;

public class WrongConnectionException : Exception
{
    public WrongConnectionException()
        : base("UTILISATEUR : stas monitor : unable to connect to the database")
    {
    }
}

