namespace Stas.Monitor.Domains.Models;

public record Alert(string TypeAlert, string AlertMessage, bool IsAlertFinished, AlertTiming AlertTiming);
