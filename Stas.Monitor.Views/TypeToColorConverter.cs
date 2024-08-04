using Avalonia.Data.Converters;
using System;
using System.Globalization;
using Stas.Monitor.Presentations;

namespace Stas.Monitor.Views;

public class TypeToColorConverter : IValueConverter
{
    public object Convert(object? value, Type targetType, object? parameter, CultureInfo culture)
    {
        // var measurement = value as MeasurementViewModel;//TODO:AOUT: à revoir/readapter
        // if (measurement == null)
        // {
        //     return null;
        // }
        //
        // if (measurement.GapMeasurement != null)
        // {
        //     switch (measurement.TypeMeasurement)
        //     {
        //         case "temperature":
        //             return "Red";
        //         case "humidite":
        //             return "Blue";
        //     }
        // }

        return null;
    }

    public object ConvertBack(object value, Type targetType, object parameter, CultureInfo culture)
    {
        throw new NotImplementedException();
    }
}
