namespace Stas.Monitor.Presentations;

public interface IThermometerUserControl
{
    event TemperatureEventHandler? TemperatureChangeRequested;

    event HumiditeEventHandler? HumiditeChangeRequested;

    delegate void TemperatureEventHandler(object? sender, MeasurementEventArgs args);

    delegate void HumiditeEventHandler(object? sender, MeasurementEventArgs args);
}
