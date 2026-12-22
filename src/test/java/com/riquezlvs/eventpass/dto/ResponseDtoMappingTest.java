package com.riquezlvs.eventpass.dto;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.Pedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResponseDtoMappingTest {

    @Test
    void eventoResponseFromDeveMapearCamposDoEvento() {
        LocalDateTime dataHora = LocalDateTime.of(2027, 5, 20, 19, 0);
        Evento evento = new Evento(1L, "Java Day", "Recife", dataHora);

        EventoResponse response = EventoResponse.from(evento);

        assertEquals(1L, response.id());
        assertEquals("Java Day", response.nome());
        assertEquals("Recife", response.cidade());
        assertEquals(dataHora, response.dataHora());
    }

    @Test
    void loteResponseFromDeveMapearCamposDoLote() {
        Lote lote = new Lote(2L, "VIP", new BigDecimal("250.00"), 100);
        lote.baixarEstoque(15);

        LoteResponse response = LoteResponse.from(lote);

        assertEquals(2L, response.id());
        assertEquals("VIP", response.nome());
        assertEquals(new BigDecimal("250.00"), response.preco());
        assertEquals(100, response.quantidadeTotal());
        assertEquals(85, response.quantidadeDisponivel());
    }

    @Test
    void pedidoResponseFromDeveMapearCamposDoPedido() {
        LocalDateTime criadoEm = LocalDateTime.of(2026, 12, 21, 21, 0);
        Pedido pedido = new Pedido(
                3L,
                1L,
                2L,
                "12345678900",
                2,
                new BigDecimal("500.00"),
                criadoEm
        );

        PedidoResponse response = PedidoResponse.from(pedido);

        assertEquals(3L, response.id());
        assertEquals(1L, response.eventoId());
        assertEquals(2L, response.loteId());
        assertEquals("12345678900", response.cpfComprador());
        assertEquals(2, response.quantidade());
        assertEquals(new BigDecimal("500.00"), response.valorTotal());
        assertEquals(criadoEm, response.criadoEm());
    }

    @Test
    void deveInstanciarMetricasEventoResponseEApiErrorResponse() {
        MetricasEventoResponse metricas = new MetricasEventoResponse(40, new BigDecimal("4000.00"));
        CampoInvalido campo = new CampoInvalido("nome", "must not be blank");
        LocalDateTime timestamp = LocalDateTime.now();
        ApiErrorResponse error = new ApiErrorResponse(
                timestamp,
                400,
                "Erro de validação",
                "Um ou mais campos estão inválidos",
                "/eventos",
                List.of(campo)
        );

        assertEquals(40, metricas.ingressosDisponivel());
        assertEquals(new BigDecimal("4000.00"), metricas.faturamentoPotencial());
        assertEquals(timestamp, error.timestamp());
        assertEquals(400, error.status());
        assertEquals("Erro de validação", error.erro());
        assertEquals("Um ou mais campos estão inválidos", error.mensagem());
        assertEquals("/eventos", error.caminho());
        assertEquals(List.of(campo), error.campos());
    }
}
