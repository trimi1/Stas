namespace Stas.Monitor.Domains;

public interface IRepository
{
    ISet<string> GetThermometerNames();
    List<Measurement> GetMeasurementsByThermometerId(string thermometerName, string TypeMeasurementArg);
}
