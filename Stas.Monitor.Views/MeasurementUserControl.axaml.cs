using System;
using Avalonia;
using Avalonia.Controls;
using Avalonia.Markup.Xaml;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views;

public partial class MeasurementUserControl : UserControl
{
    public MeasurementUserControl()
    {
        InitializeComponent();
    }

    public MeasurementUserControl(MeasurementViewModel measurementViewModel)
    {
        InitializeComponent();
        DataContext = measurementViewModel;
        if (measurementViewModel.GapMeasurement != null)
        {
            switch (measurementViewModel.TypeMeasurement)
            {
                case "temperature":
                    Background = Avalonia.Media.Brushes.Red;
                    break;
                case "humidite":
                    Background = Avalonia.Media.Brushes.Blue;
                    break;
            }
        }
    }
}
