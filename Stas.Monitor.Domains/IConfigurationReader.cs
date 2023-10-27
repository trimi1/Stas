namespace Stas.Monitor.Domains;

public interface IConfigurationReader
{
  public Configuration ReadIni(String filePath, Configuration config);
}