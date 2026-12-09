package stas.thermometer.infrastructures.dto;

import stas.thermometer.domains.MeasurementChangeCommand;

import java.time.LocalDateTime;

public record MeasurementChangeCommandDTO(String ProbeType, boolean IsIncrease, LocalDateTime dateTime) {

    public MeasurementChangeCommand MapToDomain() {
        return new MeasurementChangeCommand(ProbeType, IsIncrease);
    }
}
