namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayThermometerNames(ISet<string> thermometerNames);
}