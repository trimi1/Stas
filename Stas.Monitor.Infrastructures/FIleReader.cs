namespace Stas.Monitor.Infrastructures;

using System.Text;

public class FileReader : IFileReader
{
    public StreamReader GetStreamReader(string filePath)
    {
        return new StreamReader(new FileStream(filePath, FileMode.Open, FileAccess.Read), Encoding.UTF8);
    }
}
