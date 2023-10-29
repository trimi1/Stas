namespace Stas.Monitor.Domains;

public record Thermometer(string Name,Queue<Measurement> Measurements, Queue<Alert> Alerts);