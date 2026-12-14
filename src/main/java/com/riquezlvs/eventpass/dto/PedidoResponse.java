package com.riquezlvs.eventpass.dto;

import com.riquezlvs.eventpass.domain.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResponse(
        Long id,
        Long eventoId,
        Long loteId,
        String cpfComprador,
        int quantidade,
        BigDecimal valorTotal,
        LocalDateTime criadoEm
) {
    public static PedidoResponse from(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getEventoId(),
                pedido.getLoteId(),
                pedido.getCpfComprador(),
                pedido.getQuantidade(),
                pedido.getValorTotal(),
                pedido.getCriadoEm()
        );
    }
}
