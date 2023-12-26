package stas.thermometer;

import org.junit.jupiter.api.Test;
import stas.thermometer.domains.my_exceptions.UnableToInsertDataException;
import stas.thermometer.presentations.*;
import stas.thermometer.domains.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ThermometerPresenterTests {
    //-*-*-*-*-TEST SUR getCurrentProbe() et getCurrentProbeForMeasurement()-*-*-*-*-*-\\
    // testé si getCurrentProbe() retourne la sonde courante
    @Test
    public void ShouldReturnCurrentProbe_When_GetCurrentProbeIsCalled() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeTemperatureMocked = mock(Probe.class);
        Probe probeHumidityMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeTemperatureMocked, probeHumidityMocked));

        Field currentProbeIndexField = thermometerPresenter.getClass().getDeclaredField("currentProbeIndex");
        currentProbeIndexField.setAccessible(true);
        currentProbeIndexField.set(thermometerPresenter, 1);

        Method getCurrentProbeMethod = thermometerPresenter.getClass().getDeclaredMethod("getCurrentProbe");
        getCurrentProbeMethod.setAccessible(true);

        // Act
        Probe currentProbe = (Probe) getCurrentProbeMethod.invoke(thermometerPresenter);

        // Assert
        assertEquals(probeHumidityMocked, currentProbe);
    }

    // testé si getCurrentProbeForMeasurement() retourne la sonde courante par rapport à la mesure sur base du type de mesure
    @Test
    public void ShouldReturnCurrentProbeForMeasurement_When_GetCurrentProbeForMeasurementIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        IRepository repositoryMocked = mock(IRepository.class);

        ThermometerData thermometerDataTemperatureMocked = mock(ThermometerData.class);
        when(thermometerDataTemperatureMocked.typeMeasurement()).thenReturn("temperature");
        Probe probeTemperatureMocked = mock(Probe.class);
        when(probeTemperatureMocked.getThermometerData()).thenReturn(thermometerDataTemperatureMocked);

        ThermometerData thermometerDataHumidityMocked = mock(ThermometerData.class);
        when(thermometerDataHumidityMocked.typeMeasurement()).thenReturn("humidité");
        Probe probeHumidityMocked = mock(Probe.class);
        when(probeHumidityMocked.getThermometerData()).thenReturn(thermometerDataHumidityMocked);

        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeTemperatureMocked, probeHumidityMocked));

        Field currentProbeIndexField = thermometerPresenter.getClass().getDeclaredField("currentProbeIndex");
        currentProbeIndexField.setAccessible(true);
        currentProbeIndexField.set(thermometerPresenter, 1);

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("humidité");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);

        Method getCurrentProbeForMeasurementMethod = thermometerPresenter.getClass().getDeclaredMethod("getCurrentProbeForMeasurement", MeasurementAndAlert.class);
        getCurrentProbeForMeasurementMethod.setAccessible(true);

        // Act
        Probe currentProbeForMeasurement = (Probe) getCurrentProbeForMeasurementMethod.invoke(thermometerPresenter, measurementAndAlertMocked);

        // Assert
        assertEquals(probeHumidityMocked, currentProbeForMeasurement);
    }


    //-*-*-*-*-TEST SUR LES FORMATERS-*-*-*-*-*-\\
    @Test
    public void ShouldReturnMeasurementFormatted_When_GetMeasurementFormattedIsCalled(){
        // Arrange
        Formater formater = new Formater();
        Probe probeMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(null, formater, null, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlert = new MeasurementAndAlert(new Measurement(40.0, LocalDateTime.now(), 45.0, "temperature"), 5.0);

        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);//getThermometerData()
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");//getMeasurementFormat() -> on a le format de la mesure
        when(probeMocked.getThermometerData().typeMeasurement()).thenReturn("temperature");// pour getCurrentProbeForMeasurement(measurementAndAlert)

        // Act
        String result = thermometerPresenter.getMeasurementFormatted(measurementAndAlert);

        // Assert
        assertEquals("40,00°", result);
    }
    @Test
    public void ShouldReturnDateTimeFormatted_When_GetDateTimeFormattedIsCalled(){
        // Arrange
        Formater formater = new Formater();
        Probe probeMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(null, formater, null, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlert = new MeasurementAndAlert(new Measurement(40.0, LocalDateTime.of(2021, 1, 1, 12, 0, 0), 45.0, "temperature"), 5.0);

        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);//getThermometerData()
        when(thermometerDataMocked.getDateTimeFormat()).thenReturn("dd/MM/yyyy HH:mm:ss");//getDateTimeFormat() -> on a le format de la date
        when(probeMocked.getThermometerData().typeMeasurement()).thenReturn("temperature");// pour getCurrentProbeForMeasurement(measurementAndAlert)

        // Act
        String result = thermometerPresenter.getDateTimeFormatted(measurementAndAlert);

        // Assert
        assertEquals("01/01/2021 12:00:00", result);
    }
    @Test
    public void ShouldReturnExpectedMeasurementFormatted_When_GetExpectedMeasurementFormattedIsCalled(){
        // Arrange
        Formater formater = new Formater();
        Probe probeMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(null, formater, null, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlert = new MeasurementAndAlert(new Measurement(40.0, LocalDateTime.now(), 45.0, "temperature"), 5.0);

        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);//getThermometerData()
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");//getMeasurementFormat() -> on a le format de la mesure
        when(probeMocked.getThermometerData().typeMeasurement()).thenReturn("temperature");// pour getCurrentProbeForMeasurement(measurementAndAlert)

        // Act
        String result = thermometerPresenter.getExpectedMeasurementFormatted(measurementAndAlert);

        // Assert
        assertEquals("45,00°", result);
    }
    @Test
    public void ShouldReturnGapMeasurementFormatted_When_GetGapMeasurementFormattedIsCalled(){
        // Arrange
        Formater formater = new Formater();
        Probe probeMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(null, formater, null, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlert = new MeasurementAndAlert(new Measurement(40.0, LocalDateTime.now(), 45.0, "temperature"), 5.0);

        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);//getThermometerData()
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("0.0°");//getMeasurementFormat() -> on a le format de la mesure
        when(probeMocked.getThermometerData().typeMeasurement()).thenReturn("temperature");// pour getCurrentProbeForMeasurement(measurementAndAlert)

        // Act
        String result = thermometerPresenter.getGapMeasurementFormatted(measurementAndAlert);

        // Assert
        assertEquals("5,0°", result);
    }


    //-*-*-*-*-TEST SUR displayAndSaveThermometer()-*-*-*-*-*-\\
    // testé si displayAndSaveThermometer() affiche le nom de la configuration et sauvegarde la configuration dans la base de données
    @Test
    public void ShouldDisplayConfigNameAndSaveConfigInDB_When_ThermometerIsNotInDB() throws UnableToInsertDataException {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeTemperatureMocked = mock(Probe.class);
        Probe probeHumidityMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeTemperatureMocked, probeHumidityMocked));

        when(repositoryMocked.getThermometerName()).thenReturn("test");
        when(repositoryMocked.isThermometerInDB()).thenReturn(false);

        // Act
        thermometerPresenter.displayAndSaveThermometer();

        // Assert
        verify(viewMocked, times(1)).displayConfigName("test");
        verify(repositoryMocked, times(1)).saveThermometer();
    }


    //-*-*-*-*-TEST SUR displayMeasurement()-*-*-*-*-*-\\
    // testé si displayMeasurement() affiche la mesure
    @Test
    public void ShouldDisplayMeasurement_When_DisplayMeasurementIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        FunctionalFormater functionalFormaterMocked = mock(FunctionalFormater.class);
        when(formaterMocked.getFormatter(Double.class)).thenReturn(functionalFormaterMocked);
        when(formaterMocked.getFormatter(LocalDateTime.class)).thenReturn(functionalFormaterMocked);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("temperature");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);

        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");

        when(functionalFormaterMocked.format("00.00°", measurementAndAlertMocked.measurement().measurementValue())).thenReturn("40,00°");
        when(functionalFormaterMocked.format("dd/MM/yyyy HH:mm:ss", measurementAndAlertMocked.measurement().dateTime())).thenReturn("01/01/2023 12:00:00");

        Method displayMeasurementMethod = thermometerPresenter.getClass().getDeclaredMethod("displayMeasurement", MeasurementAndAlert.class);
        displayMeasurementMethod.setAccessible(true);

        // Act
        displayMeasurementMethod.invoke(thermometerPresenter, measurementAndAlertMocked);

        // Assert
        verify(viewMocked, times(1)).displayAverageMeasurement(any(MeasurementViewModel.class));
    }


    //-*-*-*-*-TEST SUR saveMeasurement() et saveMeasurementWithAlert()-*-*-*-*-*-\\
    // testé si saveMeasurement() sauvegarde la mesure dans la base de données (il rentre dans le else du if)
    @Test
    public void ShouldSaveMeasurement_When_SaveMeasurementIsCalledWithoutAlert() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        FunctionalFormater functionalFormaterMocked = mock(FunctionalFormater.class);
        when(formaterMocked.getFormatter(Double.class)).thenReturn(functionalFormaterMocked);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("temperature");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);
        when(measurementMocked.measurementValue()).thenReturn(40.0);
        when(measurementMocked.dateTime()).thenReturn(LocalDateTime.now());
        when(measurementAndAlertMocked.gapMeasurement()).thenReturn(0.0);

        when(functionalFormaterMocked.format(any(String.class), any(Double.class))).thenReturn("40,00°");

        Method saveMeasurementMethod = ThermometerPresenter.class.getDeclaredMethod("saveMeasurement", MeasurementAndAlert.class);
        saveMeasurementMethod.setAccessible(true);

        // Act
        saveMeasurementMethod.invoke(thermometerPresenter, measurementAndAlertMocked);

        // Assert
        verify(repositoryMocked, times(1)).saveMeasurement(any(String.class), any(String.class), any(LocalDateTime.class));
        verify(repositoryMocked, times(0)).saveMeasurementWithAlert(any(String[].class), any(LocalDateTime.class));
    }

    // testé si saveMeasurement() sauvegarde la mesure avec alerte dans la base de données (il rentre dans la condition du if)
    @Test
    public void ShouldSaveMeasurementWithAlert_When_GapMeasurementIsNotZero() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        FunctionalFormater functionalFormaterMocked = mock(FunctionalFormater.class);
        when(formaterMocked.getFormatter(Double.class)).thenReturn(functionalFormaterMocked);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("temperature");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);
        when(measurementMocked.measurementValue()).thenReturn(40.0);
        when(measurementMocked.dateTime()).thenReturn(LocalDateTime.now());
        when(measurementAndAlertMocked.gapMeasurement()).thenReturn(5.0);

        when(functionalFormaterMocked.format(any(String.class), any(Double.class))).thenReturn("40,00°");

        Method saveMeasurementMethod = ThermometerPresenter.class.getDeclaredMethod("saveMeasurement", MeasurementAndAlert.class);
        saveMeasurementMethod.setAccessible(true);

        // Act
        saveMeasurementMethod.invoke(thermometerPresenter, measurementAndAlertMocked);

        // Assert
        verify(repositoryMocked, times(0)).saveMeasurement(any(String.class), any(String.class), any(LocalDateTime.class));
        verify(repositoryMocked, times(1)).saveMeasurementWithAlert(any(String[].class), any(LocalDateTime.class));
    }

    // testé si saveMeasurementWithAlert() sauvegarde la mesure avec alerte dans la base de données et affiche la mesure avec alerte
    @Test
    public void ShouldSaveMeasurementWithAlertAndDisplayAlert_When_SaveMeasurementWithAlertIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        IRepository repositoryMocked = mock(IRepository.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        Probe probeMocked = mock(Probe.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        LocalDateTime dateTime = LocalDateTime.now();
        String[] measurementAndAlertList = {"0.0", "humidity", "3.0", "2.0"};
        double gapMeasurement = 0.0;

        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, null, repositoryMocked, List.of(probeMocked));

        Method saveMeasurementWithAlertMethod = thermometerPresenter.getClass().getDeclaredMethod("saveMeasurementWithAlert", Probe.class, LocalDateTime.class, String[].class, double.class);
        saveMeasurementWithAlertMethod.setAccessible(true);

        // Act
        saveMeasurementWithAlertMethod.invoke(thermometerPresenter, probeMocked, dateTime, measurementAndAlertList, gapMeasurement);

        // Assert
        verify(viewMocked, times(1)).showAlert(any(AlertViewModel.class));
    }


    //-*-*-*-*-TEST POUR SAVOIR SI UnableToInsertDataException EST LEVEE-*-*-*-*-*-\\
    // testé si UnableToInsertDataException est levée quand dans saveMeasurement(), repository.saveMeasurement() lève une exception
    @Test
    public void ShouldCatchUnableToInsertDataException_When_SaveMeasurementIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        FunctionalFormater functionalFormaterMocked = mock(FunctionalFormater.class);
        when(formaterMocked.getFormatter(Double.class)).thenReturn(functionalFormaterMocked);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("temperature");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);
        when(measurementMocked.measurementValue()).thenReturn(40.0);
        when(measurementMocked.dateTime()).thenReturn(LocalDateTime.now());
        when(measurementAndAlertMocked.gapMeasurement()).thenReturn(0.0);

        when(functionalFormaterMocked.format(any(String.class), any(Double.class))).thenReturn("40,00°");

        doThrow(new UnableToInsertDataException()).when(repositoryMocked).saveMeasurement(any(String.class), any(String.class), any(LocalDateTime.class));

        Method saveMeasurementMethod = ThermometerPresenter.class.getDeclaredMethod("saveMeasurement", MeasurementAndAlert.class);
        saveMeasurementMethod.setAccessible(true);

        // Act
        saveMeasurementMethod.invoke(thermometerPresenter, measurementAndAlertMocked);

        // Assert
        verify(viewMocked, times(1)).displayOutput("Utilisateur : stas thermometer : unable to insert data\n");
    }

    // testé si UnableToInsertDataException est levée quand dans displayAndSaveThermometer(), repository.saveThermometer() lève une exception
    @Test
    public void ShouldCatchUnableToInsertDataException_When_DisplayAndSaveThermometerIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        when(repositoryMocked.getThermometerName()).thenReturn("Thermometer Name");
        when(repositoryMocked.isThermometerInDB()).thenReturn(false);

        doThrow(new UnableToInsertDataException()).when(repositoryMocked).saveThermometer();

        // Act
        thermometerPresenter.displayAndSaveThermometer();

        // Assert
        verify(viewMocked, times(1)).displayOutput("Utilisateur : stas thermometer : unable to insert data\n");
    }


    //-*-*-*-*-TEST SUR onNext()-*-*-*-*-*-\\
    // testé si onNext() appelle la méthode displayMeasurement() et saveMeasurement() avec la mesure
    @Test
    public void ShouldCallDisplayAndSaveMeasurement_When_OnNextIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        Formater formaterMocked = mock(Formater.class);
        FunctionalFormater functionalFormaterMocked = mock(FunctionalFormater.class);
        when(formaterMocked.getFormatter(Double.class)).thenReturn(functionalFormaterMocked);
        when(formaterMocked.getFormatter(LocalDateTime.class)).thenReturn(functionalFormaterMocked); // Ajoutez cette ligne
        IRepository repositoryMocked = mock(IRepository.class);
        Probe probeMocked = mock(Probe.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.typeMeasurement()).thenReturn("temperature");
        when(thermometerDataMocked.getMeasurementFormat()).thenReturn("00.00°");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, formaterMocked, repositoryMocked, List.of(probeMocked));

        MeasurementAndAlert measurementAndAlertMocked = mock(MeasurementAndAlert.class);
        Measurement measurementMocked = mock(Measurement.class);
        when(measurementMocked.typeMeasurement()).thenReturn("temperature");
        when(measurementAndAlertMocked.measurement()).thenReturn(measurementMocked);
        when(measurementMocked.measurementValue()).thenReturn(40.0);
        when(measurementMocked.dateTime()).thenReturn(LocalDateTime.now());
        when(measurementAndAlertMocked.gapMeasurement()).thenReturn(0.0);

        when(functionalFormaterMocked.format(any(String.class), any(Double.class))).thenReturn("40,00°");
        when(functionalFormaterMocked.format(any(String.class), any(LocalDateTime.class))).thenReturn("01/01/2022 12:00:00"); // Ajoutez cette ligne

        // Act
        thermometerPresenter.onNext(measurementAndAlertMocked);

        // Assert
        verify(viewMocked, times(1)).displayAverageMeasurement(any(MeasurementViewModel.class));
        verify(repositoryMocked, times(1)).saveMeasurement(any(String.class), any(String.class), any(LocalDateTime.class));
    }


    //-*-*-*-*-TEST SUR RunMainLoop()-*-*-*-*-*-\\
    // testé si ProcessCommand() retourne true si la commande est valide
    @Test
    public void ShouldReturnTrue_When_ProcessCommandIsCalledWithValidCommand() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        IRepository repositoryMocked = mock(IRepository.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        Probe probeMocked = mock(Probe.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, null, repositoryMocked, List.of(probeMocked));

        Method processCommandMethod = thermometerPresenter.getClass().getDeclaredMethod("processCommand", String.class);
        processCommandMethod.setAccessible(true);

        // Act & Assert
        assertFalse((Boolean) processCommandMethod.invoke(thermometerPresenter, "h"));
        assertTrue((Boolean) processCommandMethod.invoke(thermometerPresenter, "q"));
        assertFalse((Boolean) processCommandMethod.invoke(thermometerPresenter, "r"));
        assertFalse((Boolean) processCommandMethod.invoke(thermometerPresenter, "m"));
        assertFalse((Boolean) processCommandMethod.invoke(thermometerPresenter, "s"));
        assertFalse((Boolean) processCommandMethod.invoke(thermometerPresenter, "invalid_command"));
    }

    // testé si raiseMeasurement() appelle la méthode changeMeasurement() de la sonde courante avec le paramètre '+'
    @Test
    public void ShouldCallChangeMeasurementWithPlus_When_RaiseMeasurementIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        IRepository repositoryMocked = mock(IRepository.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        Probe probeMocked = mock(Probe.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, null, repositoryMocked, List.of(probeMocked));

        Method raiseMeasurementMethod = thermometerPresenter.getClass().getDeclaredMethod("raiseMeasurement");
        raiseMeasurementMethod.setAccessible(true);

        // Act
        raiseMeasurementMethod.invoke(thermometerPresenter);

        // Assert
        verify(probeMocked, times(1)).changeMeasurement('+');
    }

    // testé si mitigateMeasurement() appelle la méthode changeMeasurement() de la sonde courante avec le paramètre '-'
    @Test
    public void ShouldCallMitigateMeasurementWithMinus_When_MitigateMeasurementIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        IRepository repositoryMocked = mock(IRepository.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        Probe probeMocked = mock(Probe.class);
        when(probeMocked.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, null, repositoryMocked, List.of(probeMocked));

        Method mitigateMeasurementMethod = thermometerPresenter.getClass().getDeclaredMethod("mitigateMeasurement");
        mitigateMeasurementMethod.setAccessible(true);

        // Act
        mitigateMeasurementMethod.invoke(thermometerPresenter);

        // Assert
        verify(probeMocked, times(1)).changeMeasurement('-');
    }

    // testé si switchProbe() appelle la méthode displayProbeName() de la vue avec le nom de la sonde courante
    @Test
    public void ShouldCallDisplayProbeName_When_SwitchProbeIsCalled() throws Exception {
        // Arrange
        ThermometerView viewMocked = mock(ThermometerView.class);
        IRepository repositoryMocked = mock(IRepository.class);
        ThermometerData thermometerDataMocked = mock(ThermometerData.class);
        Probe probeMocked1 = mock(Probe.class);
        Probe probeMocked2 = mock(Probe.class);
        when(probeMocked1.getThermometerData()).thenReturn(thermometerDataMocked);
        when(probeMocked2.getThermometerData()).thenReturn(thermometerDataMocked);
        when(thermometerDataMocked.alertsString()).thenReturn(new String[]{"Alert1", "Alert2"});
        when(thermometerDataMocked.typeMeasurement()).thenReturn("type1", "type2");
        ThermometerPresenter thermometerPresenter = new ThermometerPresenter(viewMocked, null, repositoryMocked, List.of(probeMocked1, probeMocked2));
        when(probeMocked2.getThermometerData().typeMeasurement()).thenReturn("type2");

        Method switchProbeMethod = thermometerPresenter.getClass().getDeclaredMethod("switchProbe");
        switchProbeMethod.setAccessible(true);

        // Act
        switchProbeMethod.invoke(thermometerPresenter);

        // Assert
        verify(viewMocked, times(1)).displayProbeName("type2");
    }
}
