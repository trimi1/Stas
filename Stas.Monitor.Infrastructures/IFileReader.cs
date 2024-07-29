namespace Stas.Monitor.Infrastructures;

public interface IFileReader
{
    StreamReader GetStreamReader(string filePath);
}
