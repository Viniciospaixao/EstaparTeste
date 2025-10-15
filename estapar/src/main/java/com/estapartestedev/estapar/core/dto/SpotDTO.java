package com.estapartestedev.estapar.core.dto;

import lombok.Data;

@Data
public class SpotDTO {
    private Long id;
    private String sector;
    private Double lat;
    private Double lng;
}