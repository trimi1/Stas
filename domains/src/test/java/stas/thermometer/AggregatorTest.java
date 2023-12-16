//package stas.thermometer;
//
//import org.junit.jupiter.api.Test;
//
//import stas.thermometer.domains.*;
//
//import java.time.LocalDateTime;
//
//import static org.mockito.Mockito.*;
//
//public class AggregatorTest {
//
//    //testé si calculateAverage() me renvoie bien la moyenne des mesures
//    @Test
//    public void Should_ReturnAverage_When_CalculateAverageIsCalled() {
//        TypeMeasurement typeMeasurement = TypeMeasurement.TEMPERATURE;
//        // Arrange
//        Aggregator aggregator = new Aggregator();
//        aggregator.onNext(new Measurement(18.0, LocalDateTime.now(), typeMeasurement), 18.0);
//        aggregator.onNext(new Measurement(19.0, LocalDateTime.now(), typeMeasurement), 18.0);
//        aggregator.onNext(new Measurement(20.0, LocalDateTime.now(), typeMeasurement), 18.0);
//        aggregator.onNext(new Measurement(17.0, LocalDateTime.now(), typeMeasurement), 18.0);
//
//        // Act
//        Measurement averageMeasurement = aggregator.calculateAverage();
//
//        // Assert
//        assert (averageMeasurement.measurementValue() == 18.5);
//    }
//
//    //testé si onNext() me renvoie bien la moyenne des mesures
//    @Test
//    public void Should_ReturnAverage_When_OnNextIsCalled() {
//        // Arrange
//        Aggregator aggregator = new Aggregator();
//        Subscriber<Measurement, Double> subscriberMock = mock(Subscriber.class);
//
//        aggregator.subscribe(subscriberMock);
//
//        // Act
//        Measurement m = new Measurement(18.0, LocalDateTime.now(), TypeMeasurement.TEMPERATURE);
//        for (int i = 0; i < 20; i++) {
//            aggregator.onNext(m, 18.0);
//        }
//
//        // Assert
//        verify(subscriberMock).onNext(eq(m), eq(18.0));
//        verifyNoMoreInteractions(subscriberMock);
//    }
//
//    //testé si la bonne moyenne des mesures est envoyée après 20 mesures avec OnNext()
//    @Test
//    public void Should_CallOnNextWithCorrectAverage_When_TwentyMeasurementsAdded() {
//        // Arrange
//        Aggregator aggregator = new Aggregator();
//        Subscriber<Measurement, Double>  subscriberMock = mock(Subscriber.class);
//        aggregator.subscribe(subscriberMock);
//
//        // Act
//        double expectedTemperature = 29.0;
//        for (int i = 0; i < 20; i++) {
//            Measurement measurement = new Measurement(20.0, LocalDateTime.now(), TypeMeasurement.TEMPERATURE);
//            aggregator.onNext(measurement, expectedTemperature);
//        }
//
//        // Assert
//        verify(subscriberMock).onNext(any(Measurement.class), eq(expectedTemperature));
//        verifyNoMoreInteractions(subscriberMock);
//    }
//}
