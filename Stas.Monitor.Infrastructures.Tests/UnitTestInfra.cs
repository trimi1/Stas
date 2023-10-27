using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures.Tests;

public class Tests
{//TODO : 1)fichier bousillé,2)fichier manquant,3) fichier avec une virgule,4) fichier correcte
    [Test]
    public void Should_Throw_FileNotFoundException_When_File_Is_Missing()
    {
      string path = "";
      IniConfigurationReader readConfig = new IniConfigurationReader();
      Assert.Throws<FileNotFoundException>(() => readConfig.ReadIni(path, new Configuration()));
    }
}