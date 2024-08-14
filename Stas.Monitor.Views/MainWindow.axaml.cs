using System;
using System.Collections;
using System.Collections.Generic;
using Avalonia.Controls;
using Stas.Monitor.Presentations;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Views;

public partial class MainWindow : Window, IMainView
{
    public MainWindow()
    {
        InitializeComponent();
    }

    public IThermometerUserControl CreateThermometerUserControl(ThermometerViewModel thermometerViewModel)
    {
        var thermometerUserControl = new ThermometerUserControl(thermometerViewModel);
        return thermometerUserControl;
    }

    public void AddThermometerUserControl(IThermometerUserControl thermometerUserControl)
    {
        ThermometerItemsControl.Items.Add(thermometerUserControl);
    }

    public void ClearThermometerUserControls()
    {
        ThermometerItemsControl.Items.Clear();
    }
}
