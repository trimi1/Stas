using NSubstitute;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.ViewModelsCreation;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.Tests;

public class ThermometerViewModelCollectionTests
{
    [Test]
    public void Should_ReturnViewModelCollection_When_CreateViewModels_IsCalled()
    {
        // Arrange
        var thermometerName = "thermometerName";
        var thermometerViewModel = new ThermometerViewModel
        {
            Name = thermometerName,
            Measurements = new List<MeasurementViewModel>(),
            Alerts = new List<AlertViewModel>()
        };
        var thermometerDataService = Substitute.For<IThermometerDataService>();
        thermometerDataService.GetMeasurements(thermometerName).Returns(new List<Measurement>());
        thermometerDataService.GetAlerts(thermometerName).Returns(new List<Alert>());
        var measurementViewModelCollection = Substitute.For<IMeasurementViewModelCollection>();
        measurementViewModelCollection.CreateViewModels(Arg.Any<ICollection<Measurement>>()).Returns(new List<MeasurementViewModel>());
        var alertViewModelCollection = Substitute.For<IAlertViewModelCollection>();
        alertViewModelCollection.CreateViewModels(Arg.Any<ICollection<Alert>>()).Returns(new List<AlertViewModel>());
        var thermometerViewModelBuilderProvider = new ThermometerViewModelBuilderProvider(measurementViewModelCollection, alertViewModelCollection);
        var thermometerViewModelBuilder = new ThermometerViewModelBuilder(thermometerDataService, thermometerViewModelBuilderProvider);
        var thermometerViewModelCollection = new ThermometerViewModelCollection(thermometerViewModelBuilder);

        // Act
        var result = thermometerViewModelCollection.CreateViewModels(new List<string> { thermometerName });

        // Assert
        Assert.That(result, Is.Not.Null);
        Assert.That(result.Count, Is.EqualTo(1));
        Assert.That(result.First().Name, Is.EqualTo(thermometerName));
    }
}
