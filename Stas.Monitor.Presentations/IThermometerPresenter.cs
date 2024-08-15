namespace Stas.Monitor.Presentations;

public interface IThermometerPresenter
{
    void OnTemperatureChangeRequested(object? sender, MeasurementEventArgs measurementEventArgs);

    void OnHumiditeChangeRequested(object? sender, MeasurementEventArgs measurementEventArgs);
}
