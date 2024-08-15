namespace Stas.Monitor.Presentations;

public class MeasurementEventArgs : EventArgs
{
    public bool IsIncreased { get; }

    public string ThermometerName { get; }

    public MeasurementEventArgs(bool isIncreased, string thermometerName)
    {
        IsIncreased = isIncreased;
        ThermometerName = thermometerName;
    }

    public bool GetIsIncreased() => IsIncreased;

    public string GetThermometerName() => ThermometerName;
}
