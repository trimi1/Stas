namespace Stas.Monitor.Domains;

public interface IRepository
{
    IList<Measurement>  GetMeasurementsByThermometerName(string thermometerName);
}
