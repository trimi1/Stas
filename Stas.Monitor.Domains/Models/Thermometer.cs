namespace Stas.Monitor.Domains.Models;

public record Thermometer(string Name, ICollection<Measurement> Measurements, ICollection<Alert> Alerts);
