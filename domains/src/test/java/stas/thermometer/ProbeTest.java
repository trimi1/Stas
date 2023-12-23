//package stas.thermometer;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import stas.thermometer.domains.*;
//
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.Collections;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.*;
//
//public class ProbeTest {
//    private Probe probe;
//    private ThermometerData thermometerData;
//    private Subscriber mockSubscriber;
//
//    @BeforeEach
//    public void setup() {
//        thermometerData = new ThermometerData(TypeMeasurement.TEMPERATURE, Collections.emptyList(), new double[]{0.1, 0.2}, new String[]{"Alert1", "Alert2"});
//        probe = new Probe(thermometerData);
//        mockSubscriber = mock(Subscriber.class);
//    }

//    @Test
//    public void GivenProbe_WhenChangeMeasurementPlus_ThenMeasurementIncreased() {
//        //sans utiliser de mock
//        // Arrange
//        char choix = '+';
//        double expectedMeasurement = 0.0;
//
//        // Act
//        probe.changeMeasurement(choix);
//        probe.refresh();
//
//        // Assert
//        verify(mockSubscriber, times(1)).onNext(any(Measurement.class), anyDouble());
//    }
//
//    @Test
//    public void GivenProbe_WhenChangeMeasurementMinus_ThenMeasurementDecreased() {
//        // Arrange
//        char choix = '-';
//        double expectedMeasurement = 0.0;
//
//        // Act
//        probe.changeMeasurement(choix);
//        probe.refresh();
//
//        // Assert
//        verify(mockSubscriber, times(1)).onNext(any(Measurement.class), anyDouble());
//    }

    /*@Test
    public void GivenProbe_WhenRefresh_ThenSubscribersNotified() {
        // Arrange
        Measurement measurement = new Measurement(0.0, LocalDateTime.now(), TypeMeasurement.TEMPERATURE);
        double expectedMeasurement = 0.0;
        probe.subscribe(mockSubscriber);

        // Act
        probe.notifySubscribers(measurement, expectedMeasurement);

        // Assert
        verify(mockSubscriber, times(1)).onNext(any(Measurement.class), anyDouble());
    }

    @Test
    public void GivenProbe_WhenSubscribe_ThenSubscriberAdded() {
        // Act
        probe.subscribe(mockSubscriber);

        // Assert
        assertEquals(1, probe.getProbeSubscribers().size());
    }
}*/