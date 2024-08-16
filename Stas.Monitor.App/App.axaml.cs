using System;
using Avalonia;
using Avalonia.Controls.ApplicationLifetimes;
using Avalonia.Markup.Xaml;
using Avalonia.Threading;
using ClpNet;
using ClpNet.Extensions;
using Serilog;
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.ModelsInterfaces;
using Stas.Monitor.Infrastructures.ConfigurationReader;
using Stas.Monitor.Infrastructures.Repositories;
using Stas.Monitor.Presentations;
using Stas.Monitor.Presentations.ViewModelsCreation;
using Stas.Monitor.Views;

namespace Stas.Monitor.App;

/// <summary>
/// Ceci est le point d'entrée principal de votre application.
/// </summary>
public partial class App : Application
{
    private MainWindow? _mainWindow;
    private IConfiguration? _config;
    private MainPresenter? _mainPresenter;

    public override void Initialize()
    {
        AvaloniaXamlLoader.Load(this);

        var log = new LoggerConfiguration()
            .WriteTo.Console()
            .CreateLogger();

        Log.Logger = log;
    }

    public override void OnFrameworkInitializationCompleted()
    {
        if (ApplicationLifetime is IClassicDesktopStyleApplicationLifetime desktop)
        {
            _mainWindow = new MainWindow();
            try
            {
                string path = SetupApp(desktop.Args ?? Array.Empty<string>());
                desktop.MainWindow = _mainWindow;

                //CONFIGURATION
                IIniFileProcessor iniFileProcessor = new IniFileProcessor(new IniConfigurationParser(), new FileReader());
                IniConfigurationReader readConfig = new IniConfigurationReader(iniFileProcessor, new ConfigurationLogger());
                _config = readConfig.ReadIni(path);

                //CONNECTION INFO
                string connectionString = _config.GetConnectionString();
                string providerName = "MySql.Data.MySqlClient";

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

                DispatcherTimer timer = new DispatcherTimer();
                timer.Interval = TimeSpan.FromSeconds(2);
                timer.Tick += (sender, args) =>
                {
                    try
                    {
                        _mainPresenter.RefreshMainViewData();
                    }
                    catch (Exception e)
                    {
                        var errorWindow = new ErrorWindow();
                        errorWindow.SetMessageError("UTILISATEUR : L'erreur suivante est survenue :\n" + e.Message);
                        desktop.MainWindow = errorWindow;
                    }
                };
                timer.Start();
            }
            catch (Exception e)
            {
                var errorWindow = new ErrorWindow();
                errorWindow.SetMessageError("UTILISATEUR : L'erreur suivante est survenue :\n" + e.Message);
                desktop.MainWindow = errorWindow;
            }
        }

        base.OnFrameworkInitializationCompleted();
    }

    private string SetupApp(string[] args)
    {
        var cliParser = new CommandLineParser(args);
        if (!cliParser.HasParameter("config-file"))
        {
            throw new MissingArgumentException();
        }

        string configFilePath = cliParser.GetParameterValue("config-file");
        if (string.IsNullOrEmpty(configFilePath))
        {
            throw new Exception("monitor: configuration file path is empty");
        }

        return configFilePath;
    }
}
