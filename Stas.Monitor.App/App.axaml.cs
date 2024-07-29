using System;
using System.Linq;
using Avalonia;
using Avalonia.Controls.ApplicationLifetimes;
using Avalonia.Markup.Xaml;
using Avalonia.Threading;
using ClpNet;
using ClpNet.Extensions;
using MySql.Data.MySqlClient;
using Serilog;
using Stas.Monitor.Domains;
using Stas.Monitor.Domains.my_exceptions;
using Stas.Monitor.Infrastructures;
using Stas.Monitor.Presentations;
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

                IniConfigurationReader readConfig = new IniConfigurationReader(new IniConfigurationParser(), new FileReader(), new ConfigurationLogger());
                _config = readConfig.ReadIni(path);//**Lire le fichier de configuration et le stocker dans _config

                ConnectionDb connectionDb = new ConnectionDb(_config, "MySql.Data.MySqlClient", MySqlClientFactory.Instance);//**Créer la connexion de la BD
                IRepository repository = new Repository(connectionDb);//**Créer le repository

                _mainPresenter = new MainPresenter(new GetAndDisplayManager(repository), _mainWindow, _config.Thermometers, _config.Thermometers.First(), new DisplayMeasurementsManager());

                RefreshData(_mainPresenter);

                DispatcherTimer timer = new DispatcherTimer();
                timer.Interval = TimeSpan.FromSeconds(5);
                timer.Tick += (sender, args) =>
                {
                    RefreshData(_mainPresenter);
                };
                timer.Start();

                connectionDb.CloseConnection();//**Fermer la connexion
            }
            catch (Exception e) when (e is MissingArgumentException || e is WrongConnectionException)
            {
                _mainWindow?.DisplayError(e.Message);
                Log.Error(e,"MESSAGE D'ERREUR : {ErrorMessage}\n", e.Message);
            }
            catch ( Exception e )
            {
                e.StackTrace.ToString();
                _mainWindow?.DisplayError("UTILISATEUR : Une erreur est survenue\nVeuillez contacter le support technique pour une assistance.");
                Log.Error(e,"MESSAGE D'ERREUR : {ErrorMessage}\n", e.Message);
            }
        }

        base.OnFrameworkInitializationCompleted();
    }

    private void RefreshData(MainPresenter mainPresenter)
    {
        _mainPresenter!.GetAndDisplayMeasurementsForThermometer();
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
