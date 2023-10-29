using System;
using System.Collections.Generic;
using System.IO;
using System.Text;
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
            SetupApp(desktop?.Args ?? Array.Empty<string>());

            desktop.MainWindow = _mainWindow;
            
            DispatcherTimer.Run(() =>
            {
                Log.Logger.Information("You should starts checking for file updates here");
                return true;
            }, TimeSpan.FromSeconds(1));
        }

        base.OnFrameworkInitializationCompleted();
    }

    private void SetupApp(string[] args)
    {
      try
      {
        var cliParser = new CommandLineParser(args);
        if (!cliParser.HasParameter("config-file"))
        {
          throw new MissingArgumentException("monitor: missing configuration file argument");
        }
        string path = cliParser.GetParameterValue("config-file");

        //US1 : afficher nom
        IniConfigurationReader readConfig = new IniConfigurationReader();
        Configuration config = readConfig.ReadIni(path);
        
        //US2 : afficher les thermomètres
        CsvReader readCsv = new CsvReader();
        Queue<Measurement> measurements = readCsv.ReadMeasurements(config.getPath("mesures.csv"));
        Queue<Alert> alerts = readCsv.ReadAlerts(config.getPath("alertes.csv"));
        
        MainPresenter presenter = new MainPresenter(_mainWindow);
        presenter.PresentThermometers(config.Thermometers,measurements, alerts);
      }
      catch ( Exception e )
      {
        Console.WriteLine(e);
        throw;
      }
      
    }

}