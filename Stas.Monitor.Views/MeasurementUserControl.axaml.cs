using System;
using Avalonia;
using Avalonia.Controls;
using Avalonia.Markup.Xaml;
using Avalonia.Media;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views
{
    public partial class MeasurementUserControl : UserControl
    {
        private Border _border;

        public MeasurementUserControl()
        {
            InitializeComponent();
            _border = this.FindControl<Border>("MeasurementBorder");
        }

        public MeasurementUserControl(MeasurementViewModel measurementViewModel)
            : this()
        {
            DataContext = measurementViewModel;
        }

        protected override void OnDataContextChanged(EventArgs e)
        {
            base.OnDataContextChanged(e);

            if (DataContext is MeasurementViewModel measurementViewModel && measurementViewModel.GapMeasurement != null)
            {
                switch (measurementViewModel.TypeMeasurement)
                {
                    case "temperature":
                        _border.Background = new SolidColorBrush(Colors.Red);
                        break;
                    case "humidite":
                        _border.Background = new SolidColorBrush(Colors.Blue);
                        break;
                }
            }
        }
    }
}
