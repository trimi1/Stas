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
///
/// A NOTER !!!! : Le thermometre doit exister dans la BD et les mesures d'un thermometre spécifié dans le fichier de configuration ne doivent pas être vide !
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
                IniConfigurationReader readConfig = new IniConfigurationReader(new IniConfigurationParser(), new FileReader(), new ConfigurationLogger());
                _config = readConfig.ReadIni(path);

                //CONNECTION INFO
                string connectionString = _config.GetConnectionString();
                string providerName = "MySql.Data.MySqlClient";

                //REPOSITORIES
                IDataMapper dataMapper = new DataMapper();
                var measurementRepository = new MeasurementRepository(connectionString, providerName, dataMapper);
                var alertsRepository = new AlertRepository(connectionString, providerName, dataMapper);
                var commandRepository = new CommandRepository(connectionString, providerName, dataMapper);

                //VIEW MODELS
                var thermometersViewModelBuilder = new ThermometerViewModelBuilder(measurementRepository, alertsRepository, new MeasurementViewModelCollection(), new AlertViewModelCollection());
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
                        Environment.Exit(1);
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
