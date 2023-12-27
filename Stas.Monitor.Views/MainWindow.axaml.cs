using System.Collections.Generic;
using Stas.Monitor.Presentations;

using System.Linq;
using Avalonia.Controls;
using Avalonia.Interactivity;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    private MainPresenter _presenter;
    public MainWindow(MainPresenter presenter)
    {
        InitializeComponent();
        _presenter = presenter;
        DataContext = this;
    }

    public void DisplayMeasurements(string measurementType, List<MeasurementViewModel> measurements)
    {
        MeasurementsControl.Items.Clear();

        foreach (var measurement in measurements)
        {
            MeasurementUserControl measurementUserControl = new MeasurementUserControl(measurement);
            MeasurementsControl.Items.Add(measurement);
        }
    }

    private void Choices_SelectionChanged(object? sender, SelectionChangedEventArgs e)
    {
        string selectedThermometer = Choices.SelectedItem.ToString();
        _presenter.PresentMeasurementsForThermometer(selectedThermometer);
    }

    public ISet<string> AvailableChoices
    {
        set
        {
            Choices.Items.Clear(); //On efface les items actuels
            foreach (string val in value)
            {
                Choices.Items.Add(new ListBoxItem { Content = val });
            }

            if (Choices.Items.Count > 0)
            {
                Choices.SelectedIndex = 0;
            }
        }
    }

    public string SelectedThermometer()
    {
        if (Choices.SelectedItem is ListBoxItem selectedItem)
        {
            return selectedItem.Content.ToString();
        }
        else
        {
            return "SelectedThermometer() -> AUCUN THERMOMETRE SELECTIONNE";
        }
    }
}
