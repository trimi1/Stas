namespace Stas.Monitor.Domains;

public record Alert(string Name, DateTime Time, double ExpectedTemperature, double ActualTemperature);