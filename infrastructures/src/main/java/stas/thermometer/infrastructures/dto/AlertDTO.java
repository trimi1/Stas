package stas.thermometer.infrastructures.dto;

import java.sql.Timestamp;

public record AlertDTO(String alert_type, String alert_message, String alert_duration, boolean is_alert_finished, Timestamp start_alert_datetime, Timestamp last_updated_datetime) {}