package com.estapartestedev.estapar.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class ParkingSpot {
    @Id
    private Long id;
    private String sector;
    private double lat;
    private double lng;
    private boolean occupied;
}
