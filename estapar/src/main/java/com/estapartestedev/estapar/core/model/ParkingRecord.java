package com.estapartestedev.estapar.core.model;

import com.estapartestedev.estapar.core.enums.ParkingStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class ParkingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String licensePlate;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private String sector;
    private BigDecimal price;
    private BigDecimal appliedRate;

    @Enumerated(EnumType.STRING)
    private ParkingStatus status;


}