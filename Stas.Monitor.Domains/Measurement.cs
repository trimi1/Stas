namespace Stas.Monitor.Domains;

public record Measurement(string TypeMeasurement, DateTime Timestamp, string ValueMeasurement , string GapMeasurement);
