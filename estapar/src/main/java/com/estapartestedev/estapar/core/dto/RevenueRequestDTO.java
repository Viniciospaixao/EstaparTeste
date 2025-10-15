package com.estapartestedev.estapar.core.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class RevenueRequestDTO {
    private LocalDate date;
    private String sector;
}
