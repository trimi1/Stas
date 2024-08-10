using Stas.Monitor.Domains.Exceptions;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public class IniConfigurationParser : IIniConfigurationParser
{
    public string ParseSectionName(string line)
    {
        return line.Substring(1, line.Length - 2);
    }

    public void ParseNamesSection(string line, ISet<string> thermometers)
    {
        string[] parts = line.Split('=');
        if (parts.Length >= 2)
        {
            thermometers.Add(parts[1].Trim());
        }
    }

    public void ParsePathsSection(string line, IList<string> paths)
    {
        if (!line.Contains("=") || !line.Contains("\\") || !line.EndsWith(".csv"))
        {
            throw new MissingPathException();
        }

        paths.Add(line.Split('=')[1].Trim());
    }

    public void ParseDataConnexionSection(string line, IList<string> dataConnexion)
    {
        if (!line.Contains("="))
        {
            throw new MissingPathException();
        }

        dataConnexion.Add(line.Split('=')[1].Trim());
    }
}
