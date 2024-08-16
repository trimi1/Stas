using System.Data.Common;

namespace Stas.Monitor.Infrastructures.Repositories;

public class CommandParameterMapper : ICommandParameterMapper
{
    public void MapParameters(DbCommand command, object entity)
    {
        var properties = entity.GetType().GetProperties();
        foreach (var property in properties)
        {
            var parameter = command.CreateParameter();
            parameter.ParameterName = $"@{property.Name.ToLower()}";
            parameter.Value = property.GetValue(entity) ?? DBNull.Value;
            command.Parameters.Add(parameter);
        }
    }
}
