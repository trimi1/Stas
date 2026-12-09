using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class MeasurementViewModelCollection : IViewModelFactory<MeasurementViewModel, Measurement>, IMeasurementViewModelCollection
{
    public ICollection<MeasurementViewModel> CreateViewModels(ICollection<Measurement> measurements)
    {
        var measurementViewModels = new List<MeasurementViewModel>();

        foreach (var measurement in measurements)
        {
            MeasurementViewModel measurementViewModel = new MeasurementViewModel();
            measurementViewModel.TypeMeasurement = measurement.TypeMeasurement;
            measurementViewModel.ValueMeasurement = measurement.ValueMeasurement;
            measurementViewModel.MeasurementDateTime = measurement.MeasurementDateTime;
            measurementViewModel.IsLinkedAlert = measurement.IsLinkedAlert;

            measurementViewModels.Add(measurementViewModel);
        }

        return measurementViewModels;
    }
}
