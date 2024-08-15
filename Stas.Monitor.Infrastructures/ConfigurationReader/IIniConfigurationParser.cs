namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public interface IIniConfigurationParser
{
    string ParseSectionName(string line);

    void ParseNamesSection(string line, ISet<string> thermometers);

    void ParsePathsSection(string line, IList<string> paths);

    void ParseDataConnexionSection(string line, IList<string> dataConnexion);
}
