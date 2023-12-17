namespace Stas.Monitor.Domains;

public record Measurement(string TypeMeasurement, string ValueMeasurement,  DateTime Timestamp, string GapMeasurement);
