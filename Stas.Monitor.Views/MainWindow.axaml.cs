using System;
using System.Collections.Generic;
using System.Net.Mime;
using Avalonia.Controls;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public MainWindow()
    {
        InitializeComponent();
    }

    public void DisplayThermometerNames(ISet<string> thermometerNames)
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
      ComboBoxItem selectedItem = (ComboBoxItem)ThermometerName.SelectedItem;
      ThermometerNameSelectionner.Text = selectedItem.Content.ToString() + " sélectionné";
    }

}