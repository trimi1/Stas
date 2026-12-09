using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IAlertViewModelCollection
{
    ICollection<AlertViewModel> CreateViewModels(ICollection<Alert> alerts);
}
