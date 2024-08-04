using Stas.Monitor.Domains;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations;

public class MainPresenter
{
    private IMainView _mainWindow;

    public MainPresenter(IMainView view)
    {
        _mainWindow = view;
    }
    
}
