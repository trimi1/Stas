package stas.thermometer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import stas.thermometer.domains.*;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class ProbeTests {
    private Probe probe;
    private ThermometerData thermometerDataTemperature;
    private ThermometerData thermometerDataHumidity;
    private Subscriber mockSubscriber;

    @BeforeEach
    public void setup() {
        thermometerDataTemperature = new ThermometerData(
                "temperature",
                List.of(20.0),
                new String[]{"yyyy-MM-dd HH:mm:ss", "##.##"},
                new double[]{0.5, 0.5},
                new String[]{"Alert1", "Alert2"});
        thermometerDataHumidity = new ThermometerData(
                "humidity",
                List.of(0.5),
                new String[]{"yyyy-MM-dd HH:mm:ss", "##.##"},
                new double[]{0.04, 0.05},
                new String[]{"Alert1", "Alert2"});
        mockSubscriber = mock(Subscriber.class);
    }

    // testé si getThermometerData() retourne le ThermometerData attendu
    @Test
    public void GivenTemperatureProbe_WhenGetThermometerData_ThenThermometerDataReturned() {
        // Arrange
        probe = new Probe(thermometerDataTemperature);
        ThermometerData expectedThermometerData = new ThermometerData("temperature", Collections.emptyList(), new String[]{"yyyy-MM-dd HH:mm:ss", "##.##"}, new double[]{0.5, 0.5}, new String[]{"Alert1", "Alert2"});

        // Act
        ThermometerData actualThermometerData = probe.getThermometerData();

        // Assert
        assertAll(
                () -> assertEquals(expectedThermometerData.typeMeasurement(), actualThermometerData.typeMeasurement()),
                () -> assertEquals(expectedThermometerData.getIncrementValue(), actualThermometerData.getIncrementValue()),
                () -> assertEquals(expectedThermometerData.getErrorValue(), actualThermometerData.getErrorValue()),
                () -> assertEquals(expectedThermometerData.getDateTimeFormat(), actualThermometerData.getDateTimeFormat()),
                () -> assertEquals(expectedThermometerData.getMeasurementFormat(), actualThermometerData.getMeasurementFormat())
        );
    }

    // testé si changeMeasurement() modifie la valeur de valeurAjoutTemp avec temperature
    @Test
    public void GivenTemperatureProbe_WhenChangeMeasurementPlusMinus_ThenValeurAjoutTempIncreased() throws Exception {
        //sans utiliser de mock
        // Arrange
        probe = new Probe(thermometerDataTemperature);
        Field field = probe.getClass().getDeclaredField("valeurAjoutTemp");
        field.setAccessible(true);
        // Act
        probe.changeMeasurement('+');
        probe.changeMeasurement('+');
        probe.changeMeasurement('-');
        probe.changeMeasurement('+');

        // Assert
        assertEquals(1.0, field.get(probe));
    }
    // testé si changeMeasurement() modifie la valeur de valeurAjoutTemp avec humidité
    @Test
    public void GivenHumidityProbe_WhenChangeMeasurementPlusMinus_ThenValeurAjoutTempIncreased() throws Exception {
        //sans utiliser de mock
        // Arrange
        probe = new Probe(thermometerDataHumidity);
        Field field = probe.getClass().getDeclaredField("valeurAjoutTemp");
        field.setAccessible(true);
        // Act
        probe.changeMeasurement('+');
        probe.changeMeasurement('+');
        probe.changeMeasurement('-');
        probe.changeMeasurement('+');

        // Assert
        assertEquals(0.08, field.get(probe));
    }

    @Test
    public void GivenProbe_WhenRefresh_ThenSubscribersNotified() {
        // Arrange
        probe = new Probe(thermometerDataHumidity);

        Measurement expectedMeasurement = new Measurement(0.5, LocalDateTime.now(), 0.5, "humidité");
        Subscriber<Measurement> mockSubscriber = mock(Subscriber.class);
        probe.subscribe(mockSubscriber);

        // Act
        probe.refresh();

        // Assert
        //mettre une plage de +-0.05 pour la valeur attendue
        verify(mockSubscriber, times(1)).onNext(argThat(measurement -> measurement.measurementValue() >= expectedMeasurement.measurementValue() - 0.05 && measurement.measurementValue() <= expectedMeasurement.measurementValue() + 0.05));
    }



}