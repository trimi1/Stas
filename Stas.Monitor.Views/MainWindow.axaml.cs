using System;
using System.Collections.Generic;
using System.Linq;
using Stas.Monitor.Presentations;

using Avalonia.Controls;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public event EventHandler<string> ActOnSelectionChangedName;
    public MainWindow()
    {
        InitializeComponent();
        DataContext = this;
    }

    public void DisplayMeasurements(string measurementType, List<MeasurementViewModel> measurements)
    {
        if (measurementType == "temperature")
        {
            measurements = measurements.OrderBy(m => m.Timestamp).ToList();
            measurements = measurements.Where(m => m.TypeMeasurement == "temperature").ToList();
            foreach (var measurement in measurements)
            {
                MeasurementUserControl measurementUserControl = new MeasurementUserControl(measurement);
                MeasurementsTemperature.Items.Add(measurement);
            }
        }
        else if (measurementType == "humidite")
        {
            measurements = measurements.OrderBy(m => m.Timestamp).ToList();
            measurements = measurements.Where(m => m.TypeMeasurement == "humidite").ToList();
            foreach (var measurement in measurements)
            {
                MeasurementUserControl measurementUserControl = new MeasurementUserControl(measurement);
                MeasurementsHumidite.Items.Add(measurement);
            }
        }
    }

    public ISet<string> AvailableChoices
    {
        set
        {
            Choices.Items.Clear(); //On efface les items actuels
            foreach (string val in value)
            {
                Choices.Items.Add(new ComboBoxItem() { Content = val });
            }

            if (Choices.Items.Count > 0)
            {
                Choices.SelectedIndex = 0;
            }
        }
    }

    public void DisplayError(string errorMessage)
    {
        ErrorLabel.Content = errorMessage;
    }

    private void Choices_OnSelectionChanged(object? sender, SelectionChangedEventArgs e)
    {
        ComboBoxItem selectedItem = (ComboBoxItem)Choices.SelectedItem;
        SelectedThermo.Text = selectedItem.Content.ToString()+" séléctionné";
        ActOnSelectionChangedName?.Invoke(this, selectedItem.Content.ToString());
    }

    public void ClearItemsMeasurementsControl()
    {
        MeasurementsTemperature.Items.Clear();//Quand je change de thermo, il faut effacer les mesures de l'ancien affichage du thermo -> à remplacer par le nouveau affichage des mesures
        MeasurementsHumidite.Items.Clear();
    }
}
