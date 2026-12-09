package stas.thermometer.domains;

import java.time.LocalDateTime;

public record Alert(double gapMeasurement, boolean isAlertPositive, boolean isAlertFinished, int duration, LocalDateTime[] dateTimesAlert) {}
//LocalDateTime startAlertDatetime, LocalDateTime lastUpdatedDatetime, LocalDateTime endAlertDatetime :ordre dans le tableau