using System.Text;
using Stas.Monitor.Domains;
using Serilog;

namespace Stas.Monitor.Infrastructures;

public class IniConfigurationReader : IConfigurationReader
{
  public Configuration ReadIni(String filePath, Configuration config)
  {
    if (!File.Exists(filePath))
    {
      throw new FileNotFoundException("monitor: configuration file not found");
    }
    try
    {
      AddIniToConfiguration(filePath, config);
    }
    catch ( IOException e )
    {
      Log.Error(e, "Une erreur inconnue s'est produite.");
      throw;
    }
    return config;
  }

  private void AddIniToConfiguration(string filePath, Configuration config)
  {
    using ( StreamReader sr =
           new StreamReader(new FileStream(filePath, FileMode.Open, FileAccess.Read),
             Encoding.UTF8) )
    {
      string currentSection = "";

      while (!sr.EndOfStream)
      {
        string line = sr.ReadLine().Trim();
        if (line.StartsWith("[") && line.EndsWith("]"))
        {
          currentSection = line.Substring(1, line.Length - 2);
        }
        else if (currentSection == "names")
        {
          config.Thermometers.Add(line.Split("=")[1].Trim());
        }
        else if (currentSection == "paths")
        {
          config.Paths.Add(line.Split("=")[1].Trim());
        }
      }
    }
  }
}