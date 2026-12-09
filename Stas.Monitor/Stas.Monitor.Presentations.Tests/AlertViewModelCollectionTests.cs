using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModelsCreation;

namespace Stas.Monitor.Presentations.Tests;

public class AlertViewModelCollectionTests
{

    [Test]
    public void Should_Return_List_Of_AlertViewModel_When_CreateViewModels_Is_Called()
    {
        //Arrange
        var alertViewModelCollection = new AlertViewModelCollection();
        var alerts = new List<Alert>()
        {
            new Alert("TypeAlert1", "AlertMessage1", true, new AlertTiming("AlertDuration1", new DateTime(2023, 12, 10, 23, 25, 0), new DateTime(2023, 12, 10, 23, 25, 0))),
            new Alert("TypeAlert2", "AlertMessage2", false, new AlertTiming("AlertDuration2", new DateTime(2023, 12, 10, 23, 25, 0), new DateTime(2023, 12, 10, 23, 25, 0)))
        };
        //Act
        var alertViewModels = alertViewModelCollection.CreateViewModels(alerts);
        //Assert
        Assert.That(alertViewModels.Count, Is.EqualTo(2));
        Assert.Multiple(() =>
        {
            Assert.That(alertViewModels.First().TypeAlert, Is.EqualTo("TypeAlert1"));
            Assert.That(alertViewModels.First().AlertMessage, Is.EqualTo("AlertMessage1"));
            Assert.That(alertViewModels.First().IsAlertFinished, Is.True);
            Assert.That(alertViewModels.First().AlertDuration, Is.EqualTo("AlertDuration1"));
            Assert.That(alertViewModels.First().StartAlertDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));
            Assert.That(alertViewModels.First().LastUpdatedDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));

            Assert.That(alertViewModels.Last().TypeAlert, Is.EqualTo("TypeAlert2"));
            Assert.That(alertViewModels.Last().AlertMessage, Is.EqualTo("AlertMessage2"));
            Assert.That(alertViewModels.Last().IsAlertFinished, Is.False);
            Assert.That(alertViewModels.Last().AlertDuration, Is.EqualTo("AlertDuration2"));
            Assert.That(alertViewModels.Last().StartAlertDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));
            Assert.That(alertViewModels.Last().LastUpdatedDateTime, Is.EqualTo(new DateTime(2023, 12, 10, 23, 25, 0)));
        });
    }
}
