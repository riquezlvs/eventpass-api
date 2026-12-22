package com.riquezlvs.eventpass.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CriarLoteRequest(
        @NotBlank String nome,
        @NotNull BigDecimal preco,
        @PositiveOrZero int quantidadeTotal
) {
}
