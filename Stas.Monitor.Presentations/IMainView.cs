using Stas.Monitor.Domains;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
    void AddThermometerUserControl(IThermometerUserControl thermometerUserControl);

    IThermometerUserControl CreateThermometerUserControl(ThermometerViewModel thermometerViewModel);

    void ClearThermometerUserControls();
}
