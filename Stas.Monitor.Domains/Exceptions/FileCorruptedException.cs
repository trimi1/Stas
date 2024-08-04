namespace Stas.Monitor.Domains.Exceptions;

public class FileCorruptedException : Exception
{
    public FileCorruptedException() : base("UTILISATEUR : monitor: configuration file corrupted")
    {
    }
}
