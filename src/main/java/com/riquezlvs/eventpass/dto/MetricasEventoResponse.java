package com.riquezlvs.eventpass.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MetricasEventoResponse(
        @NotNull int ingressosDisponivel,
        @NotNull BigDecimal faturamentoPotencial
        ) {
}
