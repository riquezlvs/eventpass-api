package com.riquezlvs.eventpass.dto;

import com.riquezlvs.eventpass.domain.Lote;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record LoteResponse(
        @NotBlank Long id,
        @NotNull String nome,
        @NotBlank @PositiveOrZero BigDecimal preco,
        @NotBlank @PositiveOrZero int quantidadeTotal,
        @NotBlank @PositiveOrZero int quantidadeDisponivel
) {
    public static LoteResponse from(Lote lote){
        return new LoteResponse(
                lote.getId(),
                lote.getNome(),
                lote.getPreco(),
                lote.getQuantidadeTotal(),
                lote.getQuantidadeDisponivel()
        );
    }
}
