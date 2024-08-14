using System;
using System.Linq;
using Avalonia;
using Avalonia.Controls;
using Avalonia.Interactivity;
using Avalonia.Markup.Xaml;
using Avalonia.Media;
using Stas.Monitor.Presentations;
using Stas.Monitor.Presentations.ViewModels;

namespace Stas.Monitor.Views
{
    public partial class ThermometerUserControl : UserControl, IThermometerUserControl
    {
        private TextBlock _textBlockTemperature;

        public ThermometerUserControl()
        {
            Initialized += (sender, e) =>
            {
                _textBlockTemperature = this.FindControl<TextBlock>("TemperatureMeasurement");
                RefreshData();
            };
            InitializeComponent();
        }

        public event IThermometerUserControl.TemperatureEventHandler? TemperatureChangeRequested;

        public event IThermometerUserControl.HumiditeEventHandler? HumiditeChangeRequested;

        private void RefreshData()
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    _textBlockTemperature.Text = thermometerViewModel.Measurements.First(measurementViewModel => measurementViewModel.TypeMeasurement == "temperature").ValueMeasurement.ToString();
                }
            }
        }

        public ThermometerUserControl(ThermometerViewModel thermometerViewModel)
            : this()
        {
            DataContext = thermometerViewModel;
        }

        protected override void OnDataContextChanged(EventArgs e)
        {
            base.OnDataContextChanged(e);

            RefreshData();
        }

        private void Button_IncreaseTemperature(object? sender, RoutedEventArgs e)
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    TemperatureChangeRequested.Invoke(sender, new MeasurementEventArgs(true, thermometerViewModel.Name));
                }
            }
        }

        private void Button_DecreaseTemperature(object? sender, RoutedEventArgs e)
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    TemperatureChangeRequested.Invoke(sender, new MeasurementEventArgs(false, thermometerViewModel.Name));
                }
            }
        }

        private void Button_IncreaseHumidite(object? sender, RoutedEventArgs e)
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    HumiditeChangeRequested.Invoke(sender, new MeasurementEventArgs(true, thermometerViewModel.Name));
                }
            }
        }

        private void Button_DecreaseHumidite(object? sender, RoutedEventArgs e)
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    HumiditeChangeRequested.Invoke(sender, new MeasurementEventArgs(false, thermometerViewModel.Name));
                }
            }
        }
    }
}
