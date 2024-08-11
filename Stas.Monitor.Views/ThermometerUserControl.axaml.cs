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
    public partial class ThermometerUserControl : UserControl
    {
        private TextBlock _textBlockTemperature;
        private IMainPresenter _mainPresenter;

        public ThermometerUserControl()
        {
            Initialized += (sender, e) =>
            {
                _textBlockTemperature = this.FindControl<TextBlock>("TemperatureMeasurement");
                RefreshData();
            };
            InitializeComponent();
        }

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

        private void IncreaseTemperature(object? sender, RoutedEventArgs e)
        {
            if (IsInitialized)
            {
                if (DataContext is ThermometerViewModel thermometerViewModel)
                {
                    //TODO: le presenter doit avoir une méthode pour augmenter la température et sauvagarder une commande en BD spécifiant le thermo concerné et le type de mesure (temperature/humidite)
                    _mainPresenter.IncreaseTemperature(thermometerViewModel.Name);
                }
            }
        }
    }
}
