using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class CommandRepository : RepositoryBase, ICommandRepository
{
    private readonly IDataMapper _dataMapper;

    public CommandRepository(string connectionString, string providerName, IDataMapper dataMapper) : base(connectionString, providerName)
    {
        _dataMapper = dataMapper;
    }

    public void SaveChangeCommand(MeasurementChangeCommand measurementChangeCommand)
    {
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = "INSERT INTO command (probe_type, is_increase, date_command, id_thermometer) " +
                                          "VALUES (@probe_type, @is_increase, @date_command, @id_thermometer)";

                    _dataMapper.MapParameters(command, new
                    {
                        probe_type = measurementChangeCommand.ProbeType,
                        is_increase = measurementChangeCommand.IsIncrease,
                        date_command = measurementChangeCommand.DateCommand,
                        id_thermometer = GetThermometerIdByThermometerName(measurementChangeCommand.ThermometerName),
                    });

                    command.ExecuteNonQuery();
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToSaveDataException("UTILISATEUR : stas monitor : unable to save data", e);
        }
    }

    private int GetThermometerIdByThermometerName(string thermometerName)
    {
        try
        {
            using (var connection = OpenConnection())
            {
                using (var command = connection.CreateCommand())
                {
                    command.CommandText = "SELECT id FROM thermometers WHERE name = @thermometerName";
                    _dataMapper.MapParameters(command, new { thermometerName });

                    return (int)command.ExecuteScalar();
                }
            }
        }
        catch (Exception e)
        {
            throw new UnableToReadDataException("\nUTILISATEUR : stas monitor : unable to read data", e);
        }
    }
}
