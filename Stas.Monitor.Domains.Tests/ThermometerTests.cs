using System.Globalization;
using Stas.Monitor.Domains.Models;

namespace Stas.Monitor.Domains.Tests;

public class ThermometerTests
{
    // [Test]
    // public void Should_CreateThermometerAndReturnCorrectValues()
    // {
    //     Queue<Measurement> measurements = new Queue<Measurement>();
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:13", "20.20°", "2.2°"));
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:14", "20.40°", "2.4°"));
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:15", "20.60°", "2.6°"));
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:16", "20.80°", "2.8°"));
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:17", "21.00°", "3.0°"));
    //     measurements.Enqueue(new Measurement("temperature", "vendredi 12 octobre 2023 13:13:18", "21.20°", "3.2°"));
    //     Queue<Alert> alerts = new Queue<Alert>();
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:13", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 2.2));
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:14", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 2.4));
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:15", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 2.6));
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:16", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 2.8));
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:17", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 3.0));
    //     alerts.Enqueue(new Alert(DateTime.ParseExact("12/10/2023 13:13:18", "dd/MM/yyyy HH:mm:ss", CultureInfo.InvariantCulture), 3.2));
    //     Thermometer thermometer = new Thermometer("thermo1", measurements, alerts);
    //     Assert.AreEqual("thermo1", thermometer.Name);
    //     Assert.AreEqual(measurements, thermometer.Measurements);
    //     Assert.AreEqual(alerts, thermometer.Alerts);
    // }
}
