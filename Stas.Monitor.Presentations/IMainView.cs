using Stas.Monitor.Domains;

namespace Stas.Monitor.Presentations;

public interface IMainView
{
    Object DataContextProvider { get; set; }
}
