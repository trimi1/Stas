namespace Stas.Monitor.Presentations;

public interface IThermometerUserControl
{
    public event TemperatureEventHandler? TemperatureChangeRequested;

    public event HumiditeEventHandler? HumiditeChangeRequested;

    delegate void TemperatureEventHandler(object? sender, MeasurementEventArgs args);

    delegate void HumiditeEventHandler(object? sender, MeasurementEventArgs args);
}
