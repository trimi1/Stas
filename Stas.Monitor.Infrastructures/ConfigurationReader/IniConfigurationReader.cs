using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.ModelsInterfaces;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public class IniConfigurationReader
{
    private readonly IIniConfigurationParser _parser;
    private readonly IFileReader _fileReader;
    private readonly IConfigurationLogger _logger;

    public IniConfigurationReader(IIniConfigurationParser parser, IFileReader fileReader, IConfigurationLogger logger)
    {
        _parser = parser;
        _fileReader = fileReader;
        _logger = logger;
    }

    public IConfiguration ReadIni(string filePath)
    {
        IConfiguration config = new Configuration();
        try
        {
            AddIniToConfiguration(filePath, config);
        }
        catch (IOException e)
        {
            _logger.LogError(e, "Dev : IOException :{ErrorMessage}", e.Message);
            throw new FileNotFoundException("monitor: configuration file not found");
        }

        return config;
    }

    private void AddIniToConfiguration(string filePath, IConfiguration config)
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
}
