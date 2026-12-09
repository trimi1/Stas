using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.ModelsInterfaces;

namespace Stas.Monitor.Infrastructures.ConfigurationReader;

public class IniConfigurationReader
{
    private readonly IIniFileProcessor _iniFileProcessor;
    private readonly IConfigurationLogger _logger;

    public IniConfigurationReader(IIniFileProcessor iniFileProcessor, IConfigurationLogger logger)
    {
        _iniFileProcessor = iniFileProcessor;
        _logger = logger;
    }

    /**
     * Lit le fichier de configuration et le transforme en objet de configuration
     * @param filePath le chemin du fichier de configuration
     * @return l'objet de configuration
     * @throws FileNotFoundException si le fichier de configuration n'est pas trouvé
     */
    public IConfiguration ReadIni(string filePath)
    {
        IConfiguration config = new Configuration();
        try
        {
            _iniFileProcessor.AddIniToConfiguration(filePath, config);
        }
        catch (IOException e)
        {
            _logger.LogError(e, "Dev : IOException :{ErrorMessage}", e.Message);
            throw new FileNotFoundException("monitor: configuration file not found");
        }

        return config;
    }
}
