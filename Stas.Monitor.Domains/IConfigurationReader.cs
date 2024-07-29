namespace Stas.Monitor.Domains;

public interface IConfigurationReader
{
  public IConfiguration ReadIni(String filePath);
}
