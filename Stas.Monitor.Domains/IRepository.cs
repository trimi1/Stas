namespace Stas.Monitor.Domains;

public interface IRepository
{
    ISet<string> GetThermometerNames();
    List<Measurement> GetMeasurementsByThermometerName(string thermometerName);
}
