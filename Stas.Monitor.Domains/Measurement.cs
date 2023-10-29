namespace Stas.Monitor.Domains;

public record Measurement(string Name, DateTime Time, string Unit, double Temperature);