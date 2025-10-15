package com.estapartestedev.estapar.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class Sector {
    @Id
    private String name;
    private BigDecimal basePrice;
    private int maxCapacity;
    private int currentOccupancy;

    public double getOccupancyRate() {
        return (double) currentOccupancy / maxCapacity;
    }
}
