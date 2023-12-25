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
package stas.thermometer;

import org.junit.jupiter.api.Test;

import stas.thermometer.domains.*;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AggregatorTest {
    //--simulation de 20 mesures comprises entre 19.5 et 20.5 qui donne une moyenne de 19.80
    private final double expectedAverageTemperatures = 19.86;
    //replace expectedAverageTemperatures by the measurementValue of each measurement
    private List<Measurement> ramdomMeasurementsSimulated = List.of(
        new Measurement(20.03, LocalDateTime.now(), 20.03, "temperature"),
        new Measurement(19.52, LocalDateTime.now(), 19.52, "temperature"),
        new Measurement(19.80, LocalDateTime.now(), 19.80, "temperature"),
        new Measurement(19.71, LocalDateTime.now(), 19.71, "temperature"),
        new Measurement(20.10, LocalDateTime.now(), 20.10, "temperature"),
        new Measurement(19.62, LocalDateTime.now(), 19.62, "temperature"),
        new Measurement(19.88, LocalDateTime.now(), 19.88, "temperature"),
        new Measurement(20.00, LocalDateTime.now(), 20.00, "temperature"),
        new Measurement(19.45, LocalDateTime.now(), 19.45, "temperature"),
        new Measurement(20.37, LocalDateTime.now(), 20.37, "temperature"),
        new Measurement(19.94, LocalDateTime.now(), 19.94, "temperature"),
        new Measurement(19.77, LocalDateTime.now(), 19.77, "temperature"),
        new Measurement(19.61, LocalDateTime.now(), 19.61, "temperature"),
        new Measurement(20.15, LocalDateTime.now(), 20.15, "temperature"),
        new Measurement(19.98, LocalDateTime.now(), 19.98, "temperature"),
        new Measurement(20.02, LocalDateTime.now(), 20.02, "temperature"),
        new Measurement(19.83, LocalDateTime.now(), 19.83, "temperature"),
        new Measurement(19.74, LocalDateTime.now(), 19.74, "temperature"),
        new Measurement(19.49, LocalDateTime.now(), 19.49, "temperature"),
        new Measurement(20.25, LocalDateTime.now(), 20.25, "temperature")
);


    //\\------------------*******HAPPY PATH*********------------------//\\

    // testé si calculateAverage() me renvoie la moyenne attendue
    // expectedAverageTemperatures = 19.86
    // averageMeasurement = 19.86
    @Test
    public void Should_ReturnExpectedAverageOfTwentyMeasurementsAndSendItToSubscriber_When_calculateAverageIsCalled() throws Exception {
        //-*-*-*-ARRANGE-*-*-*-\\
        Aggregator aggregator = new Aggregator();

        //--Utilisation de la réflexion pour accéder au champ privé 'measurements'
        Field field = aggregator.getClass().getDeclaredField("measurements");
        field.setAccessible(true);

        //--On remplace la liste de mesures par la liste de mesures simulées
        field.set(aggregator, ramdomMeasurementsSimulated);

        //-*-*-*-ACT-*-*-*-\\
        //--On appelle la méthode calculateAverage() qui va calculer la moyenne des mesures simulées
        MeasurementAndAlert averageMeasurement = aggregator.calculateAverage();

        //-*-*-*-ASSERT-*-*-*-\\
        //--On vérifie que la moyenne retournée correspond bien à la moyenne des mesures simulées
        assertEquals(expectedAverageTemperatures, averageMeasurement.measurement().measurementValue());
    }

    // testé si getGapMeasurement() me renvoie 0 quand j'ajoute 2.17 à chaque mesure simulée
    // expectedAverageTemperatures = 19.86
    // addedValue                 = 2.17
    // 1ere_expectedMeasurement   = 20.03 (expectedMeasurement de la 1ere mesure simulée)
    // averageMeasurement         = 22.03
    // gap : averageMeasurement - 1ere_expectedMeasurement = 22.03 - 20.03 = 2.00
    // valeur_absolue_de_gap :    = 2.00
    // valeur_absolue_de_gap > 10% ? : valeur_absolue_de_gap > (0.1 * 1ere_expectedMeasurement) = 2.00 > (0.1 * 20.03) = 2.00 > 2.003 -> NON
    @Test
    public void Should_ReturnZero_When_GapMeasurementIsCalledAndGapMeasurementIsLessThanTenPercentOfExpectedMeasurement() throws Exception {
        // ARRANGE
        Aggregator aggregator = new Aggregator();

        //--Utilisation de la réflexion pour accéder au champ privé 'measurements'
        Field field = aggregator.getClass().getDeclaredField("measurements");
        field.setAccessible(true);

        //--ajout de 2.17 à chaque mesure simulée
        double addedValue = 2.17;
        ramdomMeasurementsSimulated = ramdomMeasurementsSimulated.stream()
                .map(originalMeasurement -> new Measurement(
                        originalMeasurement.measurementValue() + addedValue,
                        originalMeasurement.dateTime(),
                        originalMeasurement.expectedMeasurement(),
                        originalMeasurement.typeMeasurement()
                )).collect(Collectors.toList());

        //--On remplace la liste de mesures par la liste de mesures simulées
        field.set(aggregator, ramdomMeasurementsSimulated);

        // ACT
        //--On appelle la méthode calculateAverage() qui va calculer la moyenne des mesures simulées
        MeasurementAndAlert averageMeasurement = aggregator.calculateAverage();

        //--On appelle la méthode getGapMeasurement() qui va calculer la différence entre la moyenne des mesures simulées et la température attendue
        double gapMeasurement = aggregator.getGapMeasurement(averageMeasurement.measurement());

        // ASSERT
        //--On vérifie que la différence de température retournée est bien égale à 0.3
        System.out.println(gapMeasurement);
        assertEquals(0, gapMeasurement); // Utilisation d'une marge d'erreur de 0.01 pour les arrondis

        //--On vérifie que la moyenne des mesures simulées est bien égale à 22.04
        assertEquals(22.03, averageMeasurement.measurement().measurementValue());
    }

    // testé si gapMeasurement() me renvoie 2.01 quand j'ajoute 2.18 à chaque mesure simulée
    // expectedAverageTemperatures = 19.86
    // addedValue                 = 2.18
    // m1_expectedMeasurement     = 20.03 (expectedMeasurement de la 1ere mesure simulée)
    // averageMeasurement         = 22.04
    // gap : averageMeasurement - m1_expectedMeasurement = 22.04 - 20.03 = 2.01
    // valeur_absolue_de_gap :    = 2.01
    // valeur_absolue_de_gap > 10% ? : valeur_absolue_de_gap > (0.1 * m1_expectedMeasurement) = 2.01 > (0.1 * 20.03) = 2.01 > 2.003 -> OUI
    @Test
    public void Should_ReturnGapMeasurement_When_GapMeasurementIsCalledAndGapMeasurementIsGreaterThanTenPercentOfExpectedMeasurement() throws Exception {
        // ARRANGE
        Aggregator aggregator = new Aggregator();

        //--Utilisation de la réflexion pour accéder au champ privé 'measurements'
        Field field = aggregator.getClass().getDeclaredField("measurements");
        field.setAccessible(true);

        //--ajout de 2.18 à chaque mesure simulée
        double addedValue = 2.18;
        ramdomMeasurementsSimulated = ramdomMeasurementsSimulated.stream()
                .map(originalMeasurement -> new Measurement(
                        originalMeasurement.measurementValue() + addedValue,
                        originalMeasurement.dateTime(),
                        originalMeasurement.expectedMeasurement(),
                        originalMeasurement.typeMeasurement()
                )).collect(Collectors.toList());

        //--On remplace la liste de mesures par la liste de mesures simulées
        field.set(aggregator, ramdomMeasurementsSimulated);

        // ACT
        //--On appelle la méthode calculateAverage() qui va calculer la moyenne des mesures simulées
        MeasurementAndAlert averageMeasurement = aggregator.calculateAverage();

        //--On appelle la méthode getGapMeasurement() qui va calculer la différence entre la moyenne des mesures simulées et la température attendue
        double gapMeasurement = aggregator.getGapMeasurement(averageMeasurement.measurement());

        // ASSERT
        //--On vérifie que la différence de température retournée est bien égale à 0.3
        assertEquals(2.01, gapMeasurement); // Utilisation d'une marge d'erreur de 0.01 pour les arrondis

        //--On vérifie que la moyenne des mesures simulées est bien égale à 22.04
        assertEquals(22.04, averageMeasurement.measurement().measurementValue());
    }

    // testé si aggregator abonne bien le subscriber et lui envoie la moyenne des mesures simulées
    // + testé si aggregator réinitialise bien la liste de mesures avec resetMeasurement() après avoir envoyé la moyenne des mesures simulées
    // expectedAverageTemperatures = 19.86
    // averageMeasurement = 19.86
    @Test
    public void Should_SubscribeSubscriberAndSendAverageMeasurementThenResetMeasurements_When_OnNextIsCalled() throws Exception {
        // ARRANGE
        Aggregator aggregator = new Aggregator();
        Subscriber<MeasurementAndAlert> subscriberMock = mock(Subscriber.class);
        aggregator.subscribe(subscriberMock);

        //--Utilisation de la réflexion pour accéder au champ privé 'measurements'
        Field field = aggregator.getClass().getDeclaredField("measurements");
        field.setAccessible(true);

        // Créez une liste de mesures simulées initiales
        List<Measurement> initialMeasurements = new ArrayList<>(ramdomMeasurementsSimulated);

        //--On remplace la liste de mesures par la liste de mesures simulées initiales
        field.set(aggregator, initialMeasurements);

        // ACT
        //--On appelle la méthode calculateAverage() qui va calculer la moyenne des mesures simulées
        MeasurementAndAlert averageMeasurement = aggregator.calculateAverage();

        //--On appelle la méthode onNext() qui va envoyer la mesure au subscriber
        List<Measurement> copyOfInitialMeasurements = new ArrayList<>(initialMeasurements);
        for (Measurement measurement : copyOfInitialMeasurements) {
            aggregator.onNext(measurement); // Correction ici
        }

        // ASSERT
        //--On vérifie que la méthode onNext() a bien été appelée avec la moyenne des mesures simulées
        verify(subscriberMock).onNext(argThat(measurementAndAlert -> Double.compare(measurementAndAlert.measurement().measurementValue(), averageMeasurement.measurement().measurementValue()) == 0));
        verifyNoMoreInteractions(subscriberMock);

        //--On vérifie que la liste de mesures a bien été réinitialisée
        List<Measurement> measurements = (List<Measurement>) field.get(aggregator);
        assertEquals(0, measurements.size());
    }

    //\\------------------*******CAS DÉGRADÉ*********------------------//\\


}