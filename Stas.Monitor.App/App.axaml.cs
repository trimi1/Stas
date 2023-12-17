using System;
using System.Collections.Generic;
using Avalonia;
using Avalonia.Controls.ApplicationLifetimes;
using Avalonia.Markup.Xaml;
using Avalonia.Threading;
using ClpNet;
using ClpNet.Extensions;
using Serilog;
using Stas.Monitor.Domains;
using Stas.Monitor.Infrastructures;
using Stas.Monitor.Presentations;
using Stas.Monitor.Views;

namespace Stas.Monitor.App;

public partial class App : Application
{
    private MainWindow? _mainWindow;
    private Configuration _config;
    private MainPresenter _mainPresenter;

    //TODO : pour mettre à jour les mesures et alestres, pensez à mettre un attribut privé de type MainPresenter (voir comment est ce que je peux l'utiliser dans mon thread (run() ) )
    public override void Initialize()
    {
        AvaloniaXamlLoader.Load(this);

        var log = new LoggerConfiguration()
            .WriteTo.Console()
            .CreateLogger();

        Log.Logger = log; // Définit le log dans un singleton (Beurk)
    }

    public override void OnFrameworkInitializationCompleted()
    {
        if (ApplicationLifetime is IClassicDesktopStyleApplicationLifetime desktop)
        {
            _mainWindow = new MainWindow();
            try{
                string path = SetupApp(desktop?.Args ?? Array.Empty<string>());
                desktop.MainWindow = _mainWindow;
                //US1 : afficher nom
                IniConfigurationReader readConfig = new IniConfigurationReader();
                _config = readConfig.ReadIni(path);

                string connectionString = $"Server={_config.DataConnexion[0]};User={_config.DataConnexion[1]};Password={_config.DataConnexion[2]};Port=3306;";
                IRepository repository = new Repository(connectionString);

                _mainPresenter = new MainPresenter(_mainWindow, _config, repository);

                using(DispatcherTimer.Run(() => true,TimeSpan.FromSeconds(5)));
                {
                    RefreshData(_config, _mainPresenter, repository);
                }

            }
            catch (MissingArgumentException e)
            {
                Log.Error(e, "MESSAGE D'ERREUR : {ErrorMessage}\n", e.Message);
            }
            catch ( Exception e )
            {
                Log.Error(e,"MESSAGE D'ERREUR : {ErrorMessage}\n", e.Message);
            }
        }

        base.OnFrameworkInitializationCompleted();
    }

    private void RefreshData(Configuration config, MainPresenter _mainPresenter, IRepository repository)
    {
        // CsvReader readCsv = new CsvReader();
        // Queue<Measurement> measurements = readCsv.ReadMeasurements(_config.getPath("mesures.csv"));
        // Queue<Alert> alerts = readCsv.ReadAlerts(_config.getPath("alertes.csv"));

        string selectedThermometer = _mainWindow.SelectedThermometer();

        _mainPresenter.PresentMeasurementsForThermometer(_config.Thermometers);
    }

    private string SetupApp(string[] args)
    {
        var cliParser = new CommandLineParser(args);
        if (!cliParser.HasParameter("config-file"))
        {
            throw new MissingArgumentException("monitor: missing configuration file argument");
        }

        string configFilePath = cliParser.GetParameterValue("config-file");
        if (string.IsNullOrEmpty(configFilePath))
        {
            throw new Exception("monitor: configuration file path is empty");
        }
        return configFilePath;
    }
}
