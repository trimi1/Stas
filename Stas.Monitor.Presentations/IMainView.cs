namespace Stas.Monitor.Presentations;

public interface IMainView
{
  void DisplayThermometer(ISet<string> thermometerNames);
}