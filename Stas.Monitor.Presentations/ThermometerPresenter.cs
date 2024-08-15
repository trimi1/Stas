using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations;

public class ThermometerPresenter : IThermometerPresenter
{
    private readonly ICommandRepository _commandRepository;

    public ThermometerPresenter(ICommandRepository commandRepository)
    {
        _commandRepository = commandRepository;
    }

    public void OnTemperatureChangeRequested(object? sender, MeasurementEventArgs measurementEventArgs)
    {
        if (measurementEventArgs.IsIncreased)
        {
            OnIncreaseTemperatureRequested(measurementEventArgs.ThermometerName);
        }
        else
        {
            OnDecreaseTemperatureRequested(measurementEventArgs.ThermometerName);
        }
    }

    public void OnHumiditeChangeRequested(object? sender, MeasurementEventArgs measurementEventArgs)
    {
        if (measurementEventArgs.IsIncreased)
        {
            OnIncreaseHumidityRequested(measurementEventArgs.ThermometerName);
        }
        else
        {
            OnDecreaseHumidityRequested(measurementEventArgs.ThermometerName);
        }
    }

    private void OnIncreaseTemperatureRequested(string thermoName) => _commandRepository.SaveChangeCommand(new MeasurementChangeCommand(thermoName, "temperature", true, DateTime.Now));

    public void OnDecreaseTemperatureRequested(string thermoName) => _commandRepository.SaveChangeCommand(new MeasurementChangeCommand(thermoName, "temperature", false, DateTime.Now));

    public void OnIncreaseHumidityRequested(string thermoName) => _commandRepository.SaveChangeCommand(new MeasurementChangeCommand(thermoName, "humidite", true, DateTime.Now));

    public void OnDecreaseHumidityRequested(string thermoName) => _commandRepository.SaveChangeCommand(new MeasurementChangeCommand(thermoName, "humidite", false, DateTime.Now));
}
