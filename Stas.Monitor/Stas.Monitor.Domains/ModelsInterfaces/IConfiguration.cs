namespace Stas.Monitor.Domains.ModelsInterfaces;

public interface IConfiguration
{
    public IList<string> DataConnexion { get; set; }

    public ISet<string> ThermometersName { get; set; }

    public IList<string> Paths { get; set; }

    public string GetConnectionString();
}
