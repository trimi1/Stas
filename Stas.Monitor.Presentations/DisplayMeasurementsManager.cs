using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public class DisplayMeasurementsManager : IDisplayMeasurementsManager
{
    public IList<MeasurementViewModel> GetFilteredMeasurementsViewModel(IList<Measurement> measurements, string measurementType, DateTime lastMeasurementTimestamp, int durationInSeconds)
    {
        var filteredMeasurements = FilterMeasurements(measurements, measurementType, lastMeasurementTimestamp, durationInSeconds);

        var result = new List<MeasurementViewModel>();

        foreach (var m in filteredMeasurements)
        {
            var viewModel = new MeasurementViewModel
            {
                TypeMeasurement = m.TypeMeasurement,
                ValueMeasurement = m.ValueMeasurement,
                Timestamp = m.Timestamp,
                GapMeasurement = m.GapMeasurement != null ? "Erreur : " + m.GapMeasurement : null
            };

            result.Add(viewModel);
        }

        return result;
    }


    public IEnumerable<Measurement> FilterMeasurements(IList<Measurement> measurements, string measurementType, DateTime lastMeasurementTimestamp, int durationInSeconds)
    {
        var result = new List<Measurement>();

        foreach (var m in measurements)
        {
            if (m.TypeMeasurement == measurementType && (lastMeasurementTimestamp - DateTime.Parse(m.Timestamp)).TotalSeconds <= durationInSeconds)
            {
                result.Add(m);
            }
        }

        return result;
    }

    public int UpdateMeasurementsByDuration(string duration)
    {
        int durationInSeconds;
        switch (duration)
        {
            case "30 secondes":
                durationInSeconds = 30;
                break;
            case "1 minute":
                durationInSeconds = 60;
                break;
            case "5 minutes":
                durationInSeconds = 300;
                break;
            default:
                durationInSeconds = 60;
                break;
        }

        return durationInSeconds;
    }
}
