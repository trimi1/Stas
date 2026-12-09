using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.ModelsInterfaces;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public class IniFileProcessor : IIniFileProcessor
{
    private readonly IIniConfigurationParser _parser;
    private readonly IFileReader _fileReader;

    public IniFileProcessor(IIniConfigurationParser parser, IFileReader fileReader)
    {
        _parser = parser;
        _fileReader = fileReader;
    }

    /**
     * La méthode AddIniToConfiguration permet de lire un fichier de configuration au format .ini et d'ajouter les informations
     * contenues dans ce fichier à un objet de configuration.
     *  @param filePath : le chemin du fichier de configuration
     * @param config : l'objet de configuration à remplir
     */
    public void AddIniToConfiguration(string filePath, IConfiguration config)
    {
        try
        {
            using (StreamReader sr = _fileReader.GetStreamReader(filePath))
            {
                string currentSection = string.Empty;

                while (!sr.EndOfStream)
                {
                    string line = sr.ReadLine().Trim();

                    if (line.StartsWith("[") && line.EndsWith("]"))
                    {
                        currentSection = _parser.ParseSectionName(line);
                    }
                    else
                    {
                        switch (currentSection)
                        {
                            case "names":
                                _parser.ParseNamesSection(line, config.ThermometersName);
                                break;
                            case "paths":
                                _parser.ParsePathsSection(line, config.Paths);
                                break;
                            case "ConnexionDATA":
                                _parser.ParseDataConnexionSection(line, config.DataConnexion);
                                break;
                        }
                    }
                }
            }
        }
        catch (FileNotFoundException e)
        {
            throw new ConfigFileNotFoundException();
        }
    }
}
