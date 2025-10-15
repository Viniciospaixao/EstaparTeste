package com.estapartestedev.estapar.core.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SectorDTO {
    private String sector;
    @JsonAlias("base_price")
    private BigDecimal basePrice;
    private int max_capacity;
}