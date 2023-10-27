namespace Stas.Monitor.Domains;

public class Configuration
{
  ISet<string> _thermometers = new SortedSet<string>();
  IList<string> _paths = new List<string>();
  
  public Configuration()
  {
  }

  public ISet<string> Thermometers
  {
    get
    {
      return _thermometers;
    }
    set
    {
      _thermometers = value ?? throw new ArgumentException("value");
    }
  }
  
  public IList<string> Paths
  {
    get
    {
      return _paths;
    }
    set
    {
      _paths = value ?? throw new ArgumentException("value");
    }
  }
}
