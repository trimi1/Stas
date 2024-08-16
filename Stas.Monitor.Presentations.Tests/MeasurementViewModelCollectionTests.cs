using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModelsCreation;

namespace Stas.Monitor.Presentations.Tests;

public class MeasurementViewModelCollectionTests
{
    [Test]
    public void CreateViewModels_WhenCalled_ReturnsCollectionOfMeasurementViewModels()
    {
        //Arrange
        var measurementViewModelCollection = new MeasurementViewModelCollection();
        var measurements = new List<Measurement>()
        {
            new Measurement("TypeMeasurement1", "ValueMeasurement1", new DateTime(2023, 12, 10, 23, 25, 0), true),
            new Measurement("TypeMeasurement2", "ValueMeasurement2", new DateTime(2023, 12, 10, 23, 25, 0), false)
        };
        //Act
        var measurementViewModels = measurementViewModelCollection.CreateViewModels(measurements);
        //Assert
        Assert.That(measurementViewModels.Count, Is.EqualTo(2));
        Assert.Multiple(() =>
        {
            Assert.That(measurementViewModels.First().TypeMeasurement, Is.EqualTo("TypeMeasurement1"));
            Assert.That(measurementViewModels.First().ValueMeasurement, Is.EqualTo("ValueMeasurement1"));
            Assert.That(measurementViewModels.First().MeasurementDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));
            Assert.That(measurementViewModels.First().IsLinkedAlert, Is.True);

            Assert.That(measurementViewModels.Last().TypeMeasurement, Is.EqualTo("TypeMeasurement2"));
            Assert.That(measurementViewModels.Last().ValueMeasurement, Is.EqualTo("ValueMeasurement2"));
            Assert.That(measurementViewModels.Last().MeasurementDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));
            Assert.That(measurementViewModels.Last().IsLinkedAlert, Is.False);
        });
    }
}
