namespace Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

public interface IViewModelFactory<T, U>
{
    ICollection<T> CreateViewModels(ICollection<U> thermometersName);
}
