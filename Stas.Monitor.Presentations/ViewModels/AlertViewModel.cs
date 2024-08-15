namespace Stas.Monitor.Presentations.ViewModels;

public class AlertViewModel
{
    public string TypeAlert { get; set; }

    public string AlertMessage { get; set; }

    public bool IsAlertFinished { get; set; }

    public string AlertDuration { get; set; }

    public DateTime StartAlertDateTime { get; set; }

    public DateTime LastUpdatedDateTime { get; set; }

    public string GetEverything()
    {
        return $"{TypeAlert} {AlertMessage} {IsAlertFinished} {AlertDuration} {StartAlertDateTime} {LastUpdatedDateTime}";
    }
}
