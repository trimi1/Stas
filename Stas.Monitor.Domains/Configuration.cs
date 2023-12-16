using System.Collections;

namespace Stas.Monitor.Domains;

public class Configuration
{
  IList<string> _connexions = new List<string>();
  ISet<string> _thermometers = new SortedSet<string>();
  IList<string> _paths = new List<string>();

  public Configuration()
  {
  }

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

  public ISet<string> Thermometers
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

  public string getPath(string pathReasearched)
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
}
