package com.estapartestedev.estapar.core.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ParkingEventDTO {
    @JsonAlias("license_plate")
    private String licensePlate;
    @JsonAlias("entry_time")
    private LocalDateTime entryTime;
    @JsonAlias("exit_time")
    private LocalDateTime exitTime;
    @JsonAlias("event_type")
    private String eventType;
    private Double lat;
    private Double lng;
}
