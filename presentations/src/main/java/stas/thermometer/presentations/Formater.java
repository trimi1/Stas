package stas.thermometer.presentations;

import stas.thermometer.domains.Alert;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Formater {
    private final FunctionalFormater<LocalDateTime> dateFormatter = (format,date) -> {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return formatter.format(date);
    };

    private final FunctionalFormater<Double> doubleFormatter = (format,value) -> {
        DecimalFormat formatter = new DecimalFormat(format);
        return formatter.format(value);
    };

    public <T> FunctionalFormater<T> getFormatter(Class<T> type) {
        if (type == Double.class) {
            return (FunctionalFormater<T>) doubleFormatter;
        } else {
            return (FunctionalFormater<T>) dateFormatter;
        }
    }

    public String alertFormat(Alert alert, String categoryAlert, String format) {

        //LocalDateTime startAlertDatetime, LocalDateTime lastUpdatedDatetime, LocalDateTime endAlertDatetime :ordre dans le tableau
        String startAlertDatetime = dateFormatter.format(format, alert.dateTimesAlert()[0]);
        String lastUpdatedDatetime = dateFormatter.format(format, alert.dateTimesAlert()[1]);
        String endAlertDatetime = dateFormatter.format(format, alert.dateTimesAlert()[2]);

        if (alert.isAlertFinished()) {
            return String.format("Début %s - %d secondes - %s - Fin %s", startAlertDatetime, alert.duration(), categoryAlert, endAlertDatetime);
        } else {
            return String.format("Début %s - %d secondes - %s - Mise à jour %s", startAlertDatetime, alert.duration(), categoryAlert, lastUpdatedDatetime);
        }
    }
}