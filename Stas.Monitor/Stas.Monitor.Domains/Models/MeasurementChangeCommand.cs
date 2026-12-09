namespace Stas.Monitor.Domains.Models;

public record MeasurementChangeCommand(string ThermometerName, string ProbeType, bool IsIncrease, DateTime DateCommand);
