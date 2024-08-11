namespace Stas.Monitor.Domains.Models;

public record AlertTiming(string AlertDuration, DateTime StartAlertDateTime, DateTime LastUpdatedDateTime);
