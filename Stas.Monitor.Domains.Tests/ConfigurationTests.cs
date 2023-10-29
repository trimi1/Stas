namespace Stas.Monitor.Domains.Tests;

public class Tests
{
    [Test]
    public void Should_Throw_ArgumentException_When_Thermometers_Is_Null()
    {
        Configuration config = new Configuration();
        Assert.Throws<ArgumentException>(() => config.Thermometers = null);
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
        Assert.Throws<ArgumentException>(() => config.Thermometers = new SortedSet<string>());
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
      config.Thermometers.Add("t1");
      config.Paths.Add("p1");
      Assert.AreEqual("t1", config.Thermometers.First());
      Assert.AreEqual("p1", config.Paths.First());
    }
}