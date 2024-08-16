using NSubstitute;
using Stas.Monitor.Presentations.ViewModels;
using Stas.Monitor.Presentations.VIewModelsCreationInterfaces;

namespace Stas.Monitor.Presentations.Tests;

public class MainPresenterTests
{
    [Test]
    public void Given_MainPresenter_When_RefreshMainViewData_IsCalled_Then_CreateViewModels_Should_BeCalled()
    {
        // Arrange
        var mainWindow = Substitute.For<IMainView>();
        var thermometerNames = new List<string> { "thermometer1", "thermometer2" };
        var thermometerViewModelCollection = Substitute.For<IThermometerViewModelCollection>();
        var thermometerPresenter = Substitute.For<IThermometerPresenter>();
        var mainPresenter = new MainPresenter(mainWindow, thermometerNames, thermometerViewModelCollection, thermometerPresenter);

        // Act
        mainPresenter.RefreshMainViewData();

        // Assert
        thermometerViewModelCollection.Received().CreateViewModels(thermometerNames);
    }

    [Test]
    public void Given_MainPresenter_When_RefreshMainViewData_IsCalled_Then_ClearThermometerUserControls_Should_BeCalled()
    {
        // Arrange
        var mainWindow = Substitute.For<IMainView>();
        var thermometerNames = new List<string> { "thermometer1", "thermometer2" };
        var thermometerViewModelCollection = Substitute.For<IThermometerViewModelCollection>();
        var thermometerPresenter = Substitute.For<IThermometerPresenter>();
        var mainPresenter = new MainPresenter(mainWindow, thermometerNames, thermometerViewModelCollection, thermometerPresenter);

        // Act
        mainPresenter.RefreshMainViewData();

        // Assert
        mainWindow.Received().ClearThermometerUserControls();
    }

    [Test]
    public void Given_MainPresenter_When_RefreshMainViewData_IsCalled_Then_CreateThermometerUserControl_Should_BeCalled_ForEachViewModel()
    {
        // Arrange
        var mainWindow = Substitute.For<IMainView>();
        var thermometerNames = new List<string> { "thermometer1", "thermometer2" };
        var thermometerViewModelCollection = Substitute.For<IThermometerViewModelCollection>();
        var thermometerPresenter = Substitute.For<IThermometerPresenter>();
        var thermometerViewModel1 = new ThermometerViewModel();
        var thermometerViewModel2 = new ThermometerViewModel();
        thermometerViewModelCollection.CreateViewModels(thermometerNames).Returns(new List<ThermometerViewModel> { thermometerViewModel1, thermometerViewModel2 });
        var mainPresenter = new MainPresenter(mainWindow, thermometerNames, thermometerViewModelCollection, thermometerPresenter);

        // Act
        mainPresenter.RefreshMainViewData();

        // Assert
        mainWindow.Received().CreateThermometerUserControl(thermometerViewModel1);
        mainWindow.Received().CreateThermometerUserControl(thermometerViewModel2);
    }

}
