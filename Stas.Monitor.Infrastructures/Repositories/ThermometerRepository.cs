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

    private DbCommand CreateCommandToSelectThermometerStatus(DbConnection connection, string thermometerName)
    {
        var command = connection.CreateCommand();
        command.CommandText = "select is_thermometer_active " +
                              "from thermometers " +
                              "where name = @thermometerName";
        var parameter = command.CreateParameter();
        parameter.ParameterName = "@thermometerName";
        parameter.Value = thermometerName;
        parameter.DbType = System.Data.DbType.String;
        command.Parameters.Add(parameter);

        return command;
    }

    public bool IsThermometerOn(string thermometerName)
    {
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectThermometerStatus(connection, thermometerName))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        reader.Read();
                        return reader.GetBoolean(1);
                    }
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }

    private DbCommand CreateCommandToSelectThermometers(DbConnection connection)
    {
        var command = connection.CreateCommand();
        command.CommandText = "select * " +
                              "from thermometers";

        return command;
    }

    public ICollection<string> GetThermometers()
    {
        try
        {
            var thermometersName = new HashSet<string>();
            using (var connection = OpenConnection())
            {
                using (var command = CreateCommandToSelectThermometers(connection))
                {
                    using (var reader = command.ExecuteReader())
                    {
                        while (reader.Read())
                        {
                            thermometersName.Add(reader.GetString(1));
                        }
                    }
                }
            }

            return thermometersName;
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }
}
