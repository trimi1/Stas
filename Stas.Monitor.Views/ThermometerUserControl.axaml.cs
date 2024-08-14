using System;
using System.Collections.Generic;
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
        private Dictionary<string, TextBlock> _textBlocks;

        public ThermometerUserControl()
        {
            Initialized += (sender, e) =>
            {
                InitializeTextBlocks();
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
                var temperatureMeasurement = GetMeasurementViewModelByType("temperature");
                var temperatureAlert = GetAlertViewModelByType("temperature");
                var humiditeMeasurement = GetMeasurementViewModelByType("humidite");
                var humiditeAlert = GetAlertViewModelByType("humidite");

                UpdateTextBlock("TextBlockTemperature", temperatureMeasurement.ValueMeasurement);
                UpdateTextBlock("TextBlockHumidite", humiditeMeasurement.ValueMeasurement);

                if (!temperatureAlert.IsAlertFinished)
                {
                    UpdateTextBlock("TextBlockAlertMessageTemperature", temperatureAlert.AlertMessage);
                    UpdateTextBlock("TextBlockStartAlertTemperature", FormatAlertText("Début :", temperatureAlert.StartAlertDateTime));
                    UpdateTextBlock("TextBlockDurationTemperature", $"Durée : {temperatureAlert.AlertDuration}");
                    UpdateTextBlock("TextBlockLastAlertTemperature", FormatAlertText(temperatureAlert.IsAlertFinished ? "Fin :" : "Mise à jour :", temperatureAlert.LastUpdatedDateTime));
                }
                else
                {
                    UpdateTextBlock("TextBlockAlertMessageTemperature", "Pas d'alerte");
                }

                if(!humiditeAlert.IsAlertFinished)
                {
                    UpdateTextBlock("TextBlockAlertMessageHumidite", humiditeAlert.AlertMessage);
                    UpdateTextBlock("TextBlockStartAlertHumidite", FormatAlertText("Début :", humiditeAlert.StartAlertDateTime));
                    UpdateTextBlock("TextBlockDurationHumidite", $"Durée : {humiditeAlert.AlertDuration}");
                    UpdateTextBlock("TextBlockLastAlertHumidite", FormatAlertText(humiditeAlert.IsAlertFinished ? "Fin :" : "Mise à jour :", humiditeAlert.LastUpdatedDateTime));
                }
                else
                {
                    UpdateTextBlock("TextBlockAlertMessageHumidite", "Pas d'alerte");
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

        //RETURN VIEWMODEL BY TYPE
        private MeasurementViewModel GetMeasurementViewModelByType(string typeMeasurement)
        {
            if (DataContext is ThermometerViewModel thermometerViewModel)
            {
                var measurementViewModel = thermometerViewModel.Measurements.FirstOrDefault(measurementViewModel => measurementViewModel.TypeMeasurement == typeMeasurement);

                if (measurementViewModel != null)
                {
                    return measurementViewModel;
                }
            }

            return new MeasurementViewModel();
        }

        private AlertViewModel GetAlertViewModelByType(string typeAlert)
        {
            if (DataContext is ThermometerViewModel thermometerViewModel)
            {
                var alertViewModel = thermometerViewModel.Alerts.FirstOrDefault(alertViewModel => alertViewModel.TypeAlert == typeAlert);

                if (alertViewModel != null)
                {
                    return alertViewModel;
                }
            }

            return new AlertViewModel {IsAlertFinished = true};
        }

        //INITIALIZE TEXTBLOCKS
        private void InitializeTextBlocks()
        {
            _textBlocks = new Dictionary<string, TextBlock>
            {
                //Temperature
                ["TextBlockTemperature"] = this.FindControl<TextBlock>("TemperatureMeasurement"),
                ["TextBlockAlertMessageTemperature"] = this.FindControl<TextBlock>("TemperatureMessageAlert"),
                ["TextBlockStartAlertTemperature"] = this.FindControl<TextBlock>("TemperatureStartAlert"),
                ["TextBlockDurationTemperature"] = this.FindControl<TextBlock>("TemperatureDuration"),
                ["TextBlockLastAlertTemperature"] = this.FindControl<TextBlock>("TemperatureLastAlert"),
                //Humidite
                ["TextBlockHumidite"] = this.FindControl<TextBlock>("HumiditeMeasurement"),
                ["TextBlockAlertMessageHumidite"] = this.FindControl<TextBlock>("HumiditeMessageAlert"),
                ["TextBlockStartAlertHumidite"] = this.FindControl<TextBlock>("HumiditeStartAlert"),
                ["TextBlockDurationHumidite"] = this.FindControl<TextBlock>("HumiditeDuration"),
                ["TextBlockLastAlertHumidite"] = this.FindControl<TextBlock>("HumiditeLastAlert")
            };
        }

        //UPDATE TEXTBLOCKS
        private void UpdateTextBlock(string key, string value)
        {
            if (_textBlocks.TryGetValue(key, out var textBlock))
            {
                textBlock.Text = value;

                if (value == "Pas d'alerte")
                {
                    textBlock.Foreground = Brushes.Black;
                }
            }
        }

        //FORMAT ALERT TEXT
        private string FormatAlertText(string prefix, DateTime? dateTime)
        {
            return $"{prefix} {dateTime?.ToString("dd/MM/yyyy à HH:mm:ss") ?? string.Empty}";
        }

        //NOTIFICATIONS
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
