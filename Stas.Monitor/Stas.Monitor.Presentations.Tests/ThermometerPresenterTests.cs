using NSubstitute;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.RepositoriesInterfaces;

namespace Stas.Monitor.Presentations.Tests;

public class ThermometerPresenterTests
{
    [Test]
    public void Given_TemperatureChangeRequested_When_IsIncreasedIsTrue_Then_CallsSaveChangeCommand_With_IncreaseTrue()
    {
        // Arrange
        var commandRepository = Substitute.For<ICommandRepository>();
        var thermometerPresenter = new ThermometerPresenter(commandRepository);
        var measurementEventArgs = new MeasurementEventArgs(true, "thermometerName");

        // Act
        thermometerPresenter.OnTemperatureChangeRequested(null, measurementEventArgs);

        // Assert
        commandRepository.Received(1).SaveChangeCommand(Arg.Is<MeasurementChangeCommand>(x => x.ThermometerName == "thermometerName" && x.IsIncrease == true));
    }

    [Test]
    public void Given_TemperatureChangeRequested_When_IsIncreasedIsFalse_Then_CallsSaveChangeCommand_With_IncreaseFalse()
    {
        // Arrange
        var commandRepository = Substitute.For<ICommandRepository>();
        var thermometerPresenter = new ThermometerPresenter(commandRepository);
        var measurementEventArgs = new MeasurementEventArgs(false, "thermometerName");

        // Act
        thermometerPresenter.OnTemperatureChangeRequested(null, measurementEventArgs);

        // Assert
        commandRepository.Received(1).SaveChangeCommand(Arg.Is<MeasurementChangeCommand>(x => x.ThermometerName == "thermometerName" && x.IsIncrease == false));
    }

    [Test]
    public void Given_HumidityChangeRequested_When_IsIncreasedIsTrue_Then_CallsSaveChangeCommand_With_IncreaseTrue()
    {
        // Arrange
        var commandRepository = Substitute.For<ICommandRepository>();
        var thermometerPresenter = new ThermometerPresenter(commandRepository);
        var measurementEventArgs = new MeasurementEventArgs(true, "thermometerName");

        // Act
        thermometerPresenter.OnHumiditeChangeRequested(null, measurementEventArgs);

        // Assert
        commandRepository.Received(1).SaveChangeCommand(Arg.Is<MeasurementChangeCommand>(x => x.ThermometerName == "thermometerName" && x.IsIncrease == true));
    }

    [Test]
    public void Given_HumidityChangeRequested_When_IsIncreasedIsFalse_Then_CallsSaveChangeCommand_With_IncreaseFalse()
    {
        // Arrange
        var commandRepository = Substitute.For<ICommandRepository>();
        var thermometerPresenter = new ThermometerPresenter(commandRepository);
        var measurementEventArgs = new MeasurementEventArgs(false, "thermometerName");

        // Act
        thermometerPresenter.OnHumiditeChangeRequested(null, measurementEventArgs);

        // Assert
        commandRepository.Received(1).SaveChangeCommand(Arg.Is<MeasurementChangeCommand>(x => x.ThermometerName == "thermometerName" && x.IsIncrease == false));
    }
}
