namespace Stas.Monitor.Domains.Models;

public record Measurement(string TypeMeasurement, string ValueMeasurement, DateTime MeasurementDateTime, bool IsLinkedAlert);
