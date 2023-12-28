namespace Stas.Monitor.Domains.my_exceptions;

public class FileCorruptedException : Exception
{
    public FileCorruptedException() : base("UTILISATEUR : monitor: configuration file corrupted")
    {
    }
}
