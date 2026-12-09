namespace Stas.Monitor.Domains.ModelsInterfaces;

public interface IConfigurationReader
{
  public IConfiguration ReadIni(String filePath);
}
