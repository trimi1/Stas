using System;
using Avalonia;
using Avalonia.Controls;
using Avalonia.Markup.Xaml;
using Avalonia.Media;
using Stas.Monitor.Domains.Models;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views
{
    public partial class ThermometerUserControl : UserControl
    {
        private Border _border;

        public ThermometerUserControl()
        {
             InitializeComponent();
            _border = this.FindControl<Border>("ThermometerBorder");
        }

        public ThermometerUserControl(ThermometerViewModel thermometerViewModel)
            : this()
        {
            DataContext = thermometerViewModel;
        }

        protected override void OnDataContextChanged(EventArgs e)
        {
            // base.OnDataContextChanged(e);//TODO:AOUT: à revoir/readapter --> cette méthode sert à changer la couleur d'une mesure quand une alert (gapMeasuremnt != 0) est déclenchée
            //
            // if (DataContext is MeasurementViewModel measurementViewModel && measurementViewModel.GapMeasurement != null)
            // {
            //     switch (measurementViewModel.TypeMeasurement)
            //     {
            //         case "temperature":
            //             _border.Background = new SolidColorBrush(Colors.Red);
            //             break;
            //         case "humidite":
            //             _border.Background = new SolidColorBrush(Colors.Blue);
            //             break;
            //     }
            // }
        }
    }
}
