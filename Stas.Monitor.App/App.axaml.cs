using System;
using System.Collections.Generic;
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
using Stas.Monitor.Domains.Exceptions;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Domains.ModelsInterfaces;
using Stas.Monitor.Domains.RepositoriesInterfaces;
using Stas.Monitor.Infrastructures;
using Stas.Monitor.Infrastructures.Repositories;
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

                string connectionString = _config.GetConnectionString();
                //IRepository repository = new Repository(connectionString, "MySql.Data.MySqlClient");//**Créer le repository


                // IMeasurementRepository measurementRepository = new MeasurementRepository(connectionString, "MySql.Data.MySqlClient");
                // ICollection<Measurement> measurements = measurementRepository.GetLatestMeasurementsByThermometerName("Living Room 1");


                IThermometerRepository thermometerRepository = new ThermometerRepository(connectionString, "MySql.Data.MySqlClient");

                ICollection<string> thermometersName = thermometerRepository.GetThermometers();

                Thermometer thermometer1111 = new Thermometer("Living Room 1111", new List<Measurement>(), new List<Alert>());
                Thermometer thermometer2222 = new Thermometer("Living Room 2222", new List<Measurement>(), new List<Alert>());
                Thermometer thermometer3333 = new Thermometer("Living Room 3333", new List<Measurement>(), new List<Alert>());

                ICollection<Thermometer> thermometers = new List<Thermometer>();

                thermometers.Add(thermometer1111);
                thermometers.Add(thermometer2222);

                ThermometerCollectionViewModel viewModel = new ThermometerCollectionViewModel();

                viewModel.Thermometers = thermometersName.Select(thermoName => new Thermometer(thermoName, new List<Measurement>(), new List<Alert>())).ToList();

                _mainWindow.DataContext = viewModel;

                foreach (var thermoName in thermometersName)
                {
                    Console.WriteLine(thermoName);

                    // IMeasurementRepository measurementRepository = new MeasurementRepository(connectionString, "MySql.Data.MySqlClient");
                    // ICollection<Measurement> measurements = measurementRepository.GetLatestMeasurementsByThermometerName(thermoName);
                    //
                    // foreach (var measurement in measurements)
                    // {
                    //     Console.WriteLine($"Measurement: {measurement.TypeMeasurement} {measurement.ValueMeasurement}");
                    // }
                }



                //_mainPresenter = new MainPresenter(new GetAndDisplayManager(repository), _mainWindow, _config.Thermometers, _config.Thermometers.First(), new DisplayMeasurementsManager());//TODO:AOUT: à remmettre/readapter

                //RefreshData(/*_mainPresenter*/repository);

                // DispatcherTimer timer = new DispatcherTimer();
                // timer.Interval = TimeSpan.FromSeconds(5);
                // timer.Tick += (sender, args) =>
                // {
                //     RefreshData(_mainPresenter);
                // };
                // timer.Start();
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

    private void RefreshData(/*MainPresenter mainPresenter*/IRepository repository)
    {
        // var thermometers = repository.GetThermometers();
        //
        // foreach (var thermometer in thermometers)
        // {
        //     var measurements = repository.GetMeasurementsByThermometerName(thermometer);
        //     Console.WriteLine($"Thermometer: {thermometer}");
        //     foreach (var measurement in measurements)
        //     {
        //         Console.WriteLine($"Measurement: {measurement.TypeMeasurement} {measurement.ValueMeasurement}");
        //
        //         var measurementId = measurement.Id;
        //         var alerts = repository.GetAlertsByMeasurementId(measurement.Id);
        //         foreach (var
        //         {
        //
        //         }
        //     }
        // }

        //_mainPresenter!.GetAndDisplayMeasurementsForThermometer();//TODO:AOUT: A READAPTER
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
