/*
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Domains;

public class ThermometerManager
{
    IThermometerRepository _thermometerRepository;
    IAlertRepository _alertRepository;
    IMeasurementRepository _measurementRepository;

    public ThermometerManager(IThermometerRepository thermometerRepository, IAlertRepository alertRepository, IMeasurementRepository measurementRepository)
    {
        _thermometerRepository = thermometerRepository;
        _alertRepository = alertRepository;
        _measurementRepository = measurementRepository;
    }

    public ISet<Thermometer> GetThermometers()
    {
        return this._thermometerRepository.GetThermometers();
    }
}
*/
