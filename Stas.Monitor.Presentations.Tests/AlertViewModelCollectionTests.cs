using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModelsCreation;

namespace Stas.Monitor.Presentations.Tests;
//consigne à respecter :
//1. Les tests unitaires suivent une convention de nommage telle que Should…, It…, ou Given...When...Then…
//2. Les tests respectent globalement le motif Arrange, Act, Assert
public class AlertViewModelCollectionTests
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
        using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.ViewModelsCreation;

public class AlertViewModelCollection : IViewModelFactory<AlertViewModel, Alert>, IAlertViewModelCollection
{
    public ICollection<AlertViewModel> CreateViewModels(ICollection<Alert> alerts)
    {
        var alertViewModels = new List<AlertViewModel>();

        foreach (var alert in alerts)
        {
            AlertViewModel alertViewModel = new AlertViewModel();
            alertViewModel.TypeAlert = alert.TypeAlert;
            alertViewModel.AlertMessage = alert.AlertMessage;
            alertViewModel.IsAlertFinished = alert.IsAlertFinished;
            alertViewModel.AlertDuration = alert.AlertTiming.AlertDuration;
            alertViewModel.StartAlertDateTime = alert.AlertTiming.StartAlertDateTime;
            alertViewModel.LastUpdatedDateTime = alert.AlertTiming.LastUpdatedDateTime;

            alertViewModels.Add(alertViewModel);
        }

        return alertViewModels;
    }
}

     */

    /*    public void Should_Return_List_Of_MesureViewModel_When_Switch_Is_Called()
    {
        IConvertor convertor = Substitute.For<IConvertor>();
        SwitcherMesure switcherMesure = new SwitcherMesure(convertor);
        IDictionary<string, IList<IMesure>> mesures = new Dictionary<string, IList<IMesure>>()
        {
            { "Temperature", new List<IMesure>() { new Mesure(new DateTime(2023, 12, 10, 23, 25, 0), "23.00", "°c", "Temperature"), new Mesure(new DateTime(2023, 12, 10, 23, 25, 30), "23.00", "°c", "Temperature")  } },
        };
        IList<MesureViewModel> mesuresReturned = new List<MesureViewModel>() { new MesureViewModel("vendredi le 12 décembre","22°c", "Temperature"), new MesureViewModel("vendredi le 12 décembre","22.50°C", "Temperature") };
        convertor.SwitchMesures(Arg.Any<IList<IMesure>>()).Returns(mesuresReturned);
        IList<MesureViewModel> listExpected = switcherMesure.Switch(mesures);
        convertor.Received(1).SwitchMesures(Arg.Any<IList<IMesure>>());
        Assert.That(listExpected, Is.EqualTo(mesuresReturned));
    }*/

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
