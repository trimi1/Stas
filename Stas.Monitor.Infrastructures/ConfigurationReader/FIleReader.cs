using System.Text;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public class FileReader : IFileReader
{
    public StreamReader GetStreamReader(string filePath)
    {
        return new StreamReader(new FileStream(filePath, FileMode.Open, FileAccess.Read), Encoding.UTF8);
    }
}
