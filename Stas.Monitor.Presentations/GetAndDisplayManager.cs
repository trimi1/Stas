using System.Diagnostics.Metrics;
using Castle.Core.Configuration;
using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class GetAndDisplayManager : IGetAndDisplayManager
{
    private readonly IRepository _repository;

    public GetAndDisplayManager(IRepository repository)
    {
        _repository = repository;
    }

    public IList<Measurement> GetAndDisplayMeasurementsForThermometer(string thermometerName)
    {
        var measurements = _repository.GetMeasurementsByThermometerName(thermometerName);
        return measurements;
    }

    public DateTime GetLastMeasurementTimestamp(IList<Measurement> measurements)
    {
        return DateTime.Parse(measurements.First().Timestamp);
    }
}
