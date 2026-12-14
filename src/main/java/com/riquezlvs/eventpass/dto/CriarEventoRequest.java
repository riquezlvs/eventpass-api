package com.riquezlvs.eventpass.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record CriarEventoRequest(
        @NotBlank String nome,
        @NotBlank String cidade,
        @Future LocalDateTime dataHora,
        PedidoResponse pedidoResponse
        ) {


}
