using System.Data.Common;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class ThermometerRepository : RepositoryBase, IThermometerRepository
{
    public ThermometerRepository(string connectionString, string providerName) : base(connectionString, providerName)
    {
    }

    private DbCommand CreateCommandToSelectThermometers(DbConnection connection)
    {
        var command = connection.CreateCommand();
        command.CommandText = "select * " +
                              "from thermometers";

        return command;
    }

    public ICollection<Thermometer> GetThermometers(ICollection<Measurement> measurements, ICollection<Alert> alerts)
    {
        try
        {
            var thermometers = new HashSet<Thermometer>();
            using (var connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectThermometers(connection))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            thermometers.Add(new Thermometer(reader.GetString(0), measurements, alerts));
                        }
                    }
                }
            }

            return thermometers;
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }
}
