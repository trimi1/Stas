namespace Stas.Monitor.Infrastructures;

public class WrongConnectionException : Exception
{
    public WrongConnectionException()
        : base("UTILISATEUR : stas monitor : unable to connect to the database")
    {
    }
}

