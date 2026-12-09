using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.Tests;

public class ConfigurationTests
{
    [Test]
    public void Should_Throw_ArgumentException_When_Thermometers_Is_Null()
    {
        Configuration config = new Configuration();
        Assert.Throws<ArgumentException>(() => config.ThermometersName = null);
    }
    [Test]
    public void Should_Throw_ArgumentException_When_Paths_Is_Null()
    {
        Configuration config = new Configuration();
        Assert.Throws<ArgumentException>(() => config.Paths = null);
    }
    [Test]
    public void Should_Throw_ArgumentException_When_Thermometers_Is_Empty()
    {
        Configuration config = new Configuration();
        Assert.Throws<ArgumentException>(() => config.ThermometersName = new SortedSet<string>());
    }

    [Test]
    public void Should_Throw_ArgumentException_When_Paths_Is_Empty()
    {
      Configuration config = new Configuration();
      Assert.Throws<ArgumentException>(() => config.Paths = new List<string>());
    }
    [Test]
    public void Should_Get_Thermometers_And_Paths()
    {
      Configuration config = new Configuration();
      config.ThermometersName.Add("t1");
      config.Paths.Add("p1");
      Assert.AreEqual("t1", config.ThermometersName.First());
      Assert.AreEqual("p1", config.Paths.First());
    }

    [Test]
    public void Should_Set_DataConnexion_When_ValidDataIsProvided()
    {
        // Arrange
        var configuration = new Configuration();
        var dataConnexion = new List<string> { "connection1", "connection2" };

        // Act
        configuration.DataConnexion = dataConnexion;

        // Assert
        Assert.AreEqual(dataConnexion, configuration.DataConnexion);
    }

    [Test]
    public void Should_Throw_ArgumentException_When_DataConnexion_Is_Null()
    {
        // Arrange
        var configuration = new Configuration();

        // Act & Assert
        Assert.Throws<ArgumentException>(() => configuration.DataConnexion = null);
    }

    [Test]
    public void Should_Return_Correct_Path_When_ExistingPathIsSearched()
    {
        // Arrange
        var configuration = new Configuration();
        configuration.Paths = new List<string> { "C:\\Path1", "D:\\Path2" };
        var pathToSearch = "Path2";

        // Act
        var result = configuration.GetPath(pathToSearch);

        // Assert
        Assert.AreEqual("D:\\Path2", result);
    }

    [Test]
    public void Should_Throw_ArgumentException_When_Path_Not_Found()
    {
        // Arrange
        var configuration = new Configuration();
        configuration.Paths = new List<string> { "C:\\Path1", "D:\\Path2" };
        var pathToSearch = "NonExistentPath";

        // Act & Assert
        Assert.Throws<ArgumentException>(() => configuration.GetPath(pathToSearch));
    }
}

