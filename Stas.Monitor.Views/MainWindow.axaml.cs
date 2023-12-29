using System;
using System.Collections.Generic;
using System.Linq;
using Stas.Monitor.Presentations;

using Avalonia.Controls;
using Avalonia.Interactivity;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public MainWindow()
    {
        InitializeComponent();
        DataContext = this;
    }

    public void DisplayMeasurements(string measurementType, List<MeasurementViewModel> measurements)
    {
        if (measurementType == "temperature")
        {
            measurements = measurements.Where(m => m.TypeMeasurement == "temperature").ToList();
            foreach (var measurement in measurements)
            {
                MeasurementUserControl measurementUserControl = new MeasurementUserControl(measurement);
                MeasurementsTemperature.Items.Add(measurement);
            }
        }
        else if (measurementType == "humidite")
        {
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

    public void ClearItemsMeasurementsControl()
    {
        MeasurementsTemperature.Items.Clear();//Quand je change de thermo, il faut effacer les mesures de l'ancien affichage du thermo -> à remplacer par le nouveau affichage des mesures
        MeasurementsHumidite.Items.Clear();
    }

    // public void DisplayInfo(string type)
    // {
    //     if (type == "temperature")
    //     {
    //         MessageLabelTemperature.Content = "Affichage temperature désactivé";
    //     }
    //     else if (type == "humidite")
    //     {
    //         MessageLabelHumidite.Content = "Affichage humidite désactivé";
    //     }
    // }

    public void DisplayError(string errorMessage)
    {
        ErrorLabel.Content = errorMessage;
    }

    public event EventHandler<string> ActOnSelectionChangedName;

    private void Choices_OnSelectionChanged(object? sender, SelectionChangedEventArgs e)
    {
        if (sender == Choices)
        {
            ComboBoxItem selectedItem = (ComboBoxItem)Choices.SelectedItem;
            SelectedThermo.Text = selectedItem.Content + " séléctionné";
            ActOnSelectionChangedName?.Invoke(this, selectedItem.Content.ToString());
        }
    }

    public event EventHandler<EventArgs> ActOnSelectionChangedTemperatureCheckBox;

    private void ToggleButton_OnIsCheckedTemperatureChanged(object? sender, RoutedEventArgs e)
    {
        ActOnSelectionChangedTemperatureCheckBox?.Invoke(this,  EventArgs.Empty);
    }

    public event EventHandler<EventArgs> ActOnSelectionChangedHumiditeCheckBox;

    private void ToggleButton_OnIsCheckedHumiditeChanged(object? sender, RoutedEventArgs e)
    {
        ActOnSelectionChangedHumiditeCheckBox?.Invoke(this,  EventArgs.Empty);
    }

    public event EventHandler<string> ActOnSelectionChangedDuration;
    private void Choices_OnDurationChanged(object? sender, SelectionChangedEventArgs e)
    {
        if (sender == Duration)
        {
            ComboBoxItem selectedItem = (ComboBoxItem)Duration.SelectedItem;
            ActOnSelectionChangedDuration?.Invoke(this, selectedItem.Content.ToString());
        };
    }
}
