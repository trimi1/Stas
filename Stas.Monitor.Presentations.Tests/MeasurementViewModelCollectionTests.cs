using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModelsCreation;

namespace Stas.Monitor.Presentations.Tests;

public class MeasurementViewModelCollectionTests
{
    /*
     Models du Domains utilisé dans presentations :
     public record Alert(string TypeAlert, string AlertMessage, bool IsAlertFinished, AlertTiming AlertTiming);
     public record AlertTiming(string AlertDuration, DateTime StartAlertDateTime, DateTime LastUpdatedDateTime);
     public record Measurement(string TypeMeasurement, string ValueMeasurement, DateTime MeasurementDateTime, bool IsLinkedAlert);

     Comment MainPresenter est initialisé dans app :
     //REPOSITORIES
                IConnectionProviderManager connectionProviderManager = new ConnectionProviderManager(connectionString, providerName);
                ICommandParameterMapper commandParameterMapper = new CommandParameterMapper();
                IDatabaseQueryExecutor databaseQueryExecutor = new DatabaseQueryExecutor(connectionProviderManager, commandParameterMapper);
                var measurementRepository = new MeasurementRepository(databaseQueryExecutor);
                var alertsRepository = new AlertRepository(databaseQueryExecutor);
                var commandRepository = new CommandRepository(databaseQueryExecutor);

                //VIEW MODELS
                var thermometerDataService = new ThermometerDataService(measurementRepository, alertsRepository);
                var thermometersViewModelBuilderProvider = new ThermometerViewModelBuilderProvider(new MeasurementViewModelCollection(), new AlertViewModelCollection());
                var thermometersViewModelBuilder = new ThermometerViewModelBuilder(thermometerDataService, thermometersViewModelBuilderProvider);
                var thermometerViewModelCollection = new ThermometerViewModelCollection(thermometersViewModelBuilder);

                //PRESENTER
                IThermometerPresenter thermometerPresenter = new ThermometerPresenter(commandRepository);
                _mainPresenter = new MainPresenter(_mainWindow, _config.ThermometersName, thermometerViewModelCollection, thermometerPresenter);

                //REFRESHING DATA
                _mainPresenter.RefreshMainViewData();


        Ce dont je vais devoir tester ici :

        public class MeasurementViewModelCollection : IViewModelFactory<MeasurementViewModel, Measurement>, IMeasurementViewModelCollection
{
    public ICollection<MeasurementViewModel> CreateViewModels(ICollection<Measurement> measurements)
    {
        var measurementViewModels = new List<MeasurementViewModel>();

        foreach (var measurement in measurements)
        {
            MeasurementViewModel measurementViewModel = new MeasurementViewModel();
            measurementViewModel.TypeMeasurement = measurement.TypeMeasurement;
            measurementViewModel.ValueMeasurement = measurement.ValueMeasurement;
            measurementViewModel.MeasurementDateTime = measurement.MeasurementDateTime;
            measurementViewModel.IsLinkedAlert = measurement.IsLinkedAlert;

            measurementViewModels.Add(measurementViewModel);
        }

        return measurementViewModels;
    }
}
        */


    /*        //Arrange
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
        });*/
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
