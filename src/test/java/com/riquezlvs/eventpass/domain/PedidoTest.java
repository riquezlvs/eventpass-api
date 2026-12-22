package com.riquezlvs.eventpass.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PedidoTest {

    @Test
    void deveCriarPedidoERetornarTodosOsAtributos() {
        LocalDateTime criadoEm = LocalDateTime.of(2026, 12, 21, 20, 30);
        Pedido pedido = new Pedido(
                10L,
                20L,
                30L,
                "12345678900",
                2,
                new BigDecimal("240.00"),
                criadoEm
        );

        assertEquals(10L, pedido.getId());
        assertEquals(20L, pedido.getEventoId());
        assertEquals(30L, pedido.getLoteId());
        assertEquals("12345678900", pedido.getCpfComprador());
        assertEquals(2, pedido.getQuantidade());
        assertEquals(new BigDecimal("240.00"), pedido.getValorTotal());
        assertEquals(criadoEm, pedido.getCriadoEm());
    }
}
