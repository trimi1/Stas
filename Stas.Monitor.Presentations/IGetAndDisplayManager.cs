using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IGetAndDisplayManager
{
    IList<Measurement> GetAndDisplayMeasurementsForThermometer(string thermometerName);

    DateTime GetLastMeasurementTimestamp(IList<Measurement> measurements);
}
