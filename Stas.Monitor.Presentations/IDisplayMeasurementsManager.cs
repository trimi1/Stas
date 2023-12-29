using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IDisplayMeasurementsManager
{
    public IList<MeasurementViewModel> GetFilteredMeasurementsViewModel(IList<Measurement> measurements, string measurementType, DateTime lastMeasurementTimestamp, int durationInSeconds);
    public int UpdateMeasurementsByDuration(string duration);
}
