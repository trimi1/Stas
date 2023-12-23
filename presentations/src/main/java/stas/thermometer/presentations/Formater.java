package stas.thermometer.presentations;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Formater {
    private final FunctionalFormater<LocalDateTime> dateFormatter = (typeFormat, date) -> {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(typeFormat);
        return formatter.format(date);
    };

    private final FunctionalFormater<Double> doubleFormatter = (typeFormat, value) -> {
        DecimalFormat formatter = new DecimalFormat(typeFormat);
        return formatter.format(value);
    };

    public <T> FunctionalFormater<T> getFormatter(Class<T> type) {
        if (type == Double.class) {
            return (FunctionalFormater<T>) doubleFormatter;
        } else {
            return (FunctionalFormater<T>) dateFormatter;
        }
    }
}