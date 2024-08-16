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

    public void AddIniToConfiguration(string filePath, IConfiguration config)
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
