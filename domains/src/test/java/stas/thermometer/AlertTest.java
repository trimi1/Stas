//package stas.thermometer;
//
//import org.junit.jupiter.api.Test;
//import stas.thermometer.domains.*;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNull;
//
//public class AlertTest {
////    public class Alert {
////        private final double expectedMeasurement;
////        private final double ecartMeasurement;
////        private final TypeMeasurement typeMeasurement;
////
////        public Alert(double averageMeasurement, double expectedMeasurement, TypeMeasurement typeMeasurement) {
////            this.typeMeasurement = typeMeasurement;
////            this.expectedMeasurement = expectedMeasurement;
////            this.ecartMeasurement = averageMeasurement - expectedMeasurement;
////        }
////
////        /**
////         * Vérifie si la différence de température est supérieur à 10% de la température attendue
////         * @return la catégorie de l'alerte
////         */
////        public String checkAlert(){
////            String category = null;
////            if (Math.abs(ecartMeasurement) >= 0.1 * expectedMeasurement) {
////                if (typeMeasurement == TypeMeasurement.TEMPERATURE){
////                    category = (ecartMeasurement > 0) ? "Surchauffe" : "Refroidissement";
////                } else {
////                    category = (ecartMeasurement > 0) ? "Trop Humide" : "Trop Sec";
////                }
////
////            }
////            return category;
////        }
////
////        public double getEcart() {
////            return Math.abs(ecartMeasurement);
////        }
////
////        public double getExpectedMeasurement() {
////            return expectedMeasurement;
////        }
////    }
//
//    //TypeMeasurement.TEMPERATURE
//    //si la température actuelle est de 20° et la température attendue est de 18°, alors la catégorie de l'alerte est "Surchauffe"
//    @Test
//    public void Should_ReturnSurchauffe_When_TemperatureIs20AndExpectedTemperatureIs18() {
//        Alert alert = new Alert(20, 18, TypeMeasurement.TEMPERATURE);
//        assertEquals("Surchauffe", alert.checkAlert());
//    }
//
//    //si la température actuelle est de 18° et la température attendue est de 20°, alors la catégorie de l'alerte est "Refroidissement"
//    @Test
//    public void Should_ReturnRefroidissement_When_TemperatureIs18AndExpectedTemperatureIs20() {
//        Alert alert = new Alert(18, 20, TypeMeasurement.TEMPERATURE);
//        assertEquals("Refroidissement", alert.checkAlert());
//    }
//
//    //si la température actuelle est de 18° et la température attendue est de 18.5°, alors la catégorie de l'alerte est null
//    @Test
//    public void Should_ReturnNull_When_TemperatureIs18AndExpectedTemperatureIs18_5() {
//        Alert alert = new Alert(18, 18.5, TypeMeasurement.TEMPERATURE);
//        assertNull(alert.checkAlert());
//    }
//
//    //si la température actuelle est de 18° et la température attendue est de 18°, alors la catégorie de l'alerte est null
//    @Test
//    public void Should_ReturnNull_When_TemperatureIs18AndExpectedTemperatureIs18() {
//        Alert alert = new Alert(18, 18, TypeMeasurement.TEMPERATURE);
//        assertNull(alert.checkAlert());
//    }
//
//    // TypeMeasurement.HUMIDITY
//    //si l'humidité actuelle est de 40% et l'humidité attendue est de 30%, alors la catégorie de l'alerte est "Trop Humide"
//    @Test
//    public void Should_ReturnTropHumide_When_HumidityIs40AndExpectedHumidityIs38() {
//        Alert alert = new Alert(40, 30, TypeMeasurement.HUMIDITY);
//        assertEquals("Trop Humide", alert.checkAlert());
//    }
//
//    //si l'humidité actuelle est de 30% et l'humidité attendue est de 40%, alors la catégorie de l'alerte est "Trop Sec"
//    @Test
//    public void Should_ReturnTropSec_When_HumidityIs38AndExpectedHumidityIs40() {
//        Alert alert = new Alert(30, 40, TypeMeasurement.HUMIDITY);
//        assertEquals("Trop Sec", alert.checkAlert());
//    }
//
//    //si l'humidité actuelle est de 30% et l'humidité attendue est de 33%, alors la catégorie de l'alerte est null
//    @Test
//    public void Should_ReturnNull_When_HumidityIs30AndExpectedHumidityIs39_5() {
//        Alert alert = new Alert(30, 33, TypeMeasurement.HUMIDITY);
//        assertNull(alert.checkAlert());
//    }
//
//    //si l'humidité actuelle est de 40% et l'humidité attendue est de 40%, alors la catégorie de l'alerte est null
//    @Test
//    public void Should_ReturnNull_When_HumidityIs40AndExpectedHumidityIs40() {
//        Alert alert = new Alert(40, 40, TypeMeasurement.HUMIDITY);
//        assertNull(alert.checkAlert());
//    }
//}
