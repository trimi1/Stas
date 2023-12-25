package stas.thermometer.presentations;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Formater {
    //private String[] formats;

    private final FunctionalFormater<LocalDateTime> dateFormatter = (format,date) -> {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return formatter.format(date);
    };

    private final FunctionalFormater<Double> doubleFormatter = (format,value) -> {
        DecimalFormat formatter = new DecimalFormat(format);
        return formatter.format(value);
    };

//    public Formater(String[] formats) {
//        this.formats = formats;
//    }

    public <T> FunctionalFormater<T> getFormatter(Class<T> type) {
        if (type == Double.class) {
            return (FunctionalFormater<T>) doubleFormatter;
        } else {
            return (FunctionalFormater<T>) dateFormatter;
        }
    }
}