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
        ScrollViewer scrollViewer = MeasurementsPanel.Children.OfType<ScrollViewer>().FirstOrDefault(sv => sv.Name == measurementType);
        if (scrollViewer == null)
        {
            scrollViewer = new ScrollViewer { Name = measurementType };
            scrollViewer.Content = new StackPanel();
            MeasurementsPanel.Children.Add(scrollViewer);
        }

        StackPanel stackPanel = (StackPanel)scrollViewer.Content;

        stackPanel.Children.Clear();

        foreach (var measurement in measurements)
        {
            var control = new MesureUserControl { Mesure = measurement };
            stackPanel.Children.Add(control);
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
        return Choices.SelectedItem.ToString();
    }
}
