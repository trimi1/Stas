using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.ModelsInterfaces;
using Stas.Monitor.Infrastructures.ConfigurationReader;

namespace Stas.Monitor.Infrastructures.Tests.ConfigurationReader;

public class ConfigurationReaderTests
{
    [Test]
    public void Should_Return_Valid_IConfiguration_When_ReadIni_Is_Called_With_Valid_File()
    {
        // Arrange
        var parser = new IniConfigurationParser();
        var fileReader = new FileReader();
        IIniFileProcessor iniFileProcessor = new IniFileProcessor(parser, fileReader);
        IConfigurationLogger logger = new ConfigurationLogger();
        var reader = new IniConfigurationReader(iniFileProcessor, logger);

        string filePath = Path.GetFullPath(Path.Combine("../../../", "resources", "validConfig.ini"));

        // Act
        var result = reader.ReadIni(filePath);

        // Assert
        Assert.That(result.ThermometersName, Contains.Item("Living Room 1"));
        Assert.That(result.Paths, Contains.Item("CSVfile\\mesures.csv"));
        Assert.That(result.DataConnexion, Contains.Item("192.168.132.200"));
        Assert.That(result.DataConnexion, Contains.Item("13306"));
        Assert.That(result.DataConnexion, Contains.Item("E200231"));
        Assert.That(result.DataConnexion, Contains.Item("0231"));
    }

    [Test]
    public void Should_Throw_ConfigFileNotFoundException_When_File_Is_Missing()
    {
        // Arrange
        var parser = new IniConfigurationParser();
        var fileReader = new FileReader();
        IIniFileProcessor iniFileProcessor = new IniFileProcessor(parser, fileReader);
        IConfigurationLogger logger = new ConfigurationLogger();
        var reader = new IniConfigurationReader(iniFileProcessor, logger);

        // Act & Assert
        Assert.Throws<ConfigFileNotFoundException>(() => reader.ReadIni("nonexistent.ini"));
    }


}
