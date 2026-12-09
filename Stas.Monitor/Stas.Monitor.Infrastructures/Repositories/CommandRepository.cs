using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Infrastructures.Repositories;

public class CommandRepository : ICommandRepository
{
    private readonly IDatabaseQueryExecutor _databaseQueryExecutor;

    public CommandRepository(IDatabaseQueryExecutor databaseQueryExecutor)
    {
        _databaseQueryExecutor = databaseQueryExecutor;
    }

    public void SaveChangeCommand(MeasurementChangeCommand measurementChangeCommand)
    {
        string commandText = "INSERT INTO command (probe_type, is_increase, date_command, id_thermometer) " +
                             "VALUES (@probe_type, @is_increase, @date_command, @id_thermometer)";

        _databaseQueryExecutor.ExecuteDataModification(
            commandText,
            new
            {
                probe_type = measurementChangeCommand.ProbeType,
                is_increase = measurementChangeCommand.IsIncrease,
                date_command = measurementChangeCommand.DateCommand,
                id_thermometer = GetThermometerIdByThermometerName(measurementChangeCommand.ThermometerName),
            });
    }

    private int GetThermometerIdByThermometerName(string thermometerName)
    {
        string commandText = "SELECT id FROM thermometers WHERE name = @thermometerName";
        return _databaseQueryExecutor.ExecuteScalarQuery<int>(commandText, new { thermometerName });
    }
}
