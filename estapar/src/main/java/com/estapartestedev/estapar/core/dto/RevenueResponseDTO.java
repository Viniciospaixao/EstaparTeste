package com.estapartestedev.estapar.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class RevenueResponseDTO {
    private BigDecimal amount;
    private String currency = "BRL";
    private LocalDateTime timestamp;


}
