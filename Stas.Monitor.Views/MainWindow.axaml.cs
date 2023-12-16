/*using System;
using System.Collections.Generic;
using Avalonia.Controls;
using Stas.Monitor.Domains;
//using Stas.Monitor.Domains;*/

using System.Collections.Generic;
using Stas.Monitor.Presentations;

/*lecon4-test*/
using System.Linq;
using Avalonia.Controls;
using Avalonia.Interactivity;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public MainWindow()
    {
        InitializeComponent();
    }

    /*public void DisplayThermometer(ISet<string> thermometerNames)
    {
      ThermometerName.SelectionChanged += (sender, args) => UpdateSelectedThermometer();
      foreach (string name in thermometerNames)
      {
        ComboBoxItem item = new ComboBoxItem();
        item.Content = name;
        ThermometerName.Items.Add(item);
      }
      ThermometerName.SelectedIndex = 0;
    }
    private void UpdateSelectedThermometer()
    {
      /*ComboBoxItem selectedItem = (ComboBoxItem)ThermometerName.SelectedItem;
      ThermometerNameSelectionner.Text = selectedItem.Content.ToString() + " sélectionné";#1#

      ComboBoxItem selectedItem = (ComboBoxItem)ThermometerName.SelectedItem;

      Measurement measurement = new Measurement("chambre", DateTime.Now, "C", 18.50);
      MesureViewModel mesureViewModel = new MesureViewModel(measurement);
      MesureUserControl mesure = new MesureUserControl(mesureViewModel);
      Mesures.Children.Add(mesure);
    }*/

    public void DisplayThermometerMeasurements(ISet<string> thermometerNames, Queue<string> measurements, Queue<string> alerts)
    {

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

    private void UpdateSelectedThermometer()
    {
        ComboBoxItem selectedItem = (ComboBoxItem)Choices.SelectedItem;

        //foreach
        // MesureViewModel mesureViewModel = new MesureViewModel(measurement);
        // MesureUserControl mesure = new MesureUserControl(mesureViewModel);
        // Mesures.Children.Add(mesure);
    }
}
