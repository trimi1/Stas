using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class AlertViewModelCollection : IViewModelFactory<AlertViewModel, Alert>, IAlertViewModelCollection
{
    public ICollection<AlertViewModel> CreateViewModels(ICollection<Alert> alerts)
    {
        var alertViewModels = new List<AlertViewModel>();

        foreach (var alert in alerts)
        {
            AlertViewModel alertViewModel = new AlertViewModel();
            alertViewModel.TypeAlert = alert.TypeAlert;
            alertViewModel.AlertMessage = alert.AlertMessage;
            alertViewModel.IsAlertFinished = alert.IsAlertFinished;
            alertViewModel.AlertDuration = alert.AlertTiming.AlertDuration;
            alertViewModel.StartAlertDateTime = alert.AlertTiming.StartAlertDateTime;
            alertViewModel.LastUpdatedDateTime = alert.AlertTiming.LastUpdatedDateTime;

            alertViewModels.Add(alertViewModel);
        }

        return alertViewModels;
    }
}
