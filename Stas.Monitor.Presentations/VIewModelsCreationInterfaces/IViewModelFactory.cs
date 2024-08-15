namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IViewModelFactory<T, TU>
{
    ICollection<T> CreateViewModels(ICollection<TU> thermometersName);
}
