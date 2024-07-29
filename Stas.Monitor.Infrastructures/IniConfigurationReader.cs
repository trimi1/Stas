using System.Text;
using Serilog;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;

namespace Stas.Monitor.Infrastructures;

public class IniConfigurationReader : IConfigurationReader
{
  public IConfiguration ReadIni(string filePath)
  {
    if (!File.Exists(filePath))
    {
      throw new FileNotFoundException("monitor: configuration file not found");
    }

    IConfiguration config = new Configuration();
    try
    {
      AddIniToConfiguration(filePath, config);
    }
    catch ( IOException e )
    {
     Log.Error(e, "Dev : IOException :{ErrorMessage}",e.Message);
    }

    return config;
  }

  private void AddIniToConfiguration(string filePath, IConfiguration config)
  {
    using (StreamReader sr = new StreamReader(new FileStream(filePath, FileMode.Open, FileAccess.Read), Encoding.UTF8))
    {
      string currentSection = string.Empty;

      while (!sr.EndOfStream)
      {
        string line = sr.ReadLine().Trim();

        if (line.StartsWith("[") && line.EndsWith("]"))
        {
          currentSection = ParseSectionName(line);
        }
        else if (currentSection == "names")
        {
          ParseNamesSection(line, config.Thermometers);
        }
        else if (currentSection == "paths")
        {
          ParsePathsSection(line, config.Paths);
        }
        else if (currentSection == "ConnexionDATA")
        {
          ParseDataConnexionSection(line, config.DataConnexion);
        }
      }
    }
  }

  private string ParseSectionName(string line)
  {
    return line.Substring(1, line.Length - 2);
  }

  private void ParseNamesSection(string line, ISet<string> thermometers)
  {
    string[] parts = line.Split('=');
    if (parts.Length >= 2)
    {
      thermometers.Add(parts[1].Trim());
    }
  }

  private void ParsePathsSection(string line, IList<string> paths)
  {
    if (!line.Contains("=") || !line.Contains("\\") || !line.EndsWith(".csv"))
    {
      throw new MissingPathException();
    }

    paths.Add(line.Split('=')[1].Trim());
  }

  private void ParseDataConnexionSection(string line, IList<string> dataConnexion)
  {
    if (!line.Contains("="))
    {
      throw new MissingPathException();
    }

    dataConnexion.Add(line.Split('=')[1].Trim());
  }
}
