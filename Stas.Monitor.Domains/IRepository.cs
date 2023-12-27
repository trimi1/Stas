namespace Stas.Monitor.Domains;

public interface IRepository
{
    ISet<string> GetThermometerNames();

    IList<Measurement>  GetMeasurementsByThermometerName(string thermometerName);
}
