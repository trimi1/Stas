namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public interface IFileReader
{
    StreamReader GetStreamReader(string filePath);
}
