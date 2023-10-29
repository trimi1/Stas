using System.Diagnostics.Metrics;
using System.Globalization;
using System.Text;
using Serilog;
using Stas.Monitor.Domains;

namespace Stas.Monitor.Infrastructures;

public class CsvReader
{
  public Queue<Measurement> ReadMeasurements(string path)
  {
    path = Path.GetFullPath(Path.Combine("../../../","resources",path));
    if (!File.Exists(path))
    {
      throw new FileNotFoundException("monitor: measurements file not found");
    }
    Queue<Measurement> measurements = new Queue<Measurement>();
    try
    {
      using ( StreamReader sr =
             new StreamReader(new FileStream(path, FileMode.Open, FileAccess.Read),
               Encoding.UTF8) )
      {
        sr.ReadLine();
        while (!sr.EndOfStream)
        {
          string line = sr.ReadLine();
          measurements.Enqueue(ParseLineMeasurement(line));
        }
      }
    }
    catch ( IOException e )
    {
      Log.Error(e, "Une erreur inconnue s'est produite.");
      throw;
    }

    return measurements;
  }
  private Measurement ParseLineMeasurement(string line)
  {
    string[] values = line.Split(",");
    return new Measurement(values[0], DateTime.Parse(values[1]), values[2], double.Parse(values[3], CultureInfo.InvariantCulture));
  }
  
  public Queue<Alert> ReadAlerts(string path)
  {
    path = Path.GetFullPath(Path.Combine("../../../","resources",path));
    if (!File.Exists(path))
    {
      throw new FileNotFoundException("monitor: measurements file not found");
    }
    Queue<Alert> alerts = new Queue<Alert>();
    try
    {
      using ( StreamReader sr =
             new StreamReader(new FileStream(path, FileMode.Open, FileAccess.Read),
               Encoding.UTF8) )
      {
        sr.ReadLine();
        while (!sr.EndOfStream)
        {
          string line = sr.ReadLine();
          alerts.Enqueue(ParseLineAlert(line));
        }
      }
    }
    catch ( IOException e )
    {
      Log.Error(e, "Une erreur inconnue s'est produite.");
      throw;
    }

    return alerts;
  }
  
  private Alert ParseLineAlert(string line)
  {
    string[] values = line.Split(",");
    return new Alert(values[0], DateTime.Parse(values[1]), double.Parse(values[2], CultureInfo.InvariantCulture), double.Parse(values[3], CultureInfo.InvariantCulture));
  }
}