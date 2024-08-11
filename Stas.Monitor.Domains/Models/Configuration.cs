using Stas.Monitor.Domains.ModelsInterfaces;

namespace Stas.Monitor.Domains.Models;

public class Configuration : IConfiguration
{
  private IList<string> _connexions = new List<string>();
  private ISet<string> _thermometers = new SortedSet<string>();
  private IList<string> _paths = new List<string>();

  public IList<string> DataConnexion
  {
    get
    {
      return _connexions;
    }

    set
    {
      if (value == null || value.Count == 0)
      {
        throw new ArgumentException("value");
      }

      _connexions = value;
    }
  }

  public ISet<string> ThermometersName
  {
    get
    {
      return _thermometers;
    }

    set
    {
      if (value == null || value.Count == 0)
      {
        throw new ArgumentException("value");
      }

      _thermometers = value;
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
      if (value == null || value.Count == 0)
      {
        throw new ArgumentException("value");
      }

      _paths = value;
    }
  }

  public string GetPath(string pathReasearched)
  {
    foreach (string path in _paths)
    {
      if (path.EndsWith(pathReasearched))
      {
        return path;
      }
    }

    throw new ArgumentException("value");
  }

  public string GetConnectionString()
  {
      return $"Server={DataConnexion[0]};Port={DataConnexion[1]};Database={DataConnexion[2]};User Id={DataConnexion[2]};Password={DataConnexion[3]};";
  }
}
