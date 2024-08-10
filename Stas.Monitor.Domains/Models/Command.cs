namespace Stas.Monitor.Domains.Models;

public record Command(string ThermometerName, string TypeCommand, bool IsIncrease);
