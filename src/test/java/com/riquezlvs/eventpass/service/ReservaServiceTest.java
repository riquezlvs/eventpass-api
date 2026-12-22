package com.riquezlvs.eventpass.service;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.EventoNaoEncontradoException;
import com.riquezlvs.eventpass.domain.exception.LoteNaoEncontradoException;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import com.riquezlvs.eventpass.dto.PedidoResponse;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import com.riquezlvs.eventpass.service.validacao.ValidadorReserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private EventoService eventoService;

    @Mock
    private ValidadorReserva validador1;

    @Mock
    private ValidadorReserva validador2;

    private ReservaService reservaService;

    @BeforeEach
    void setUp() {
        reservaService = new ReservaService(eventoService, List.of(validador1, validador2));
    }

    @Test
    void deveReservarComSucessoExecutarValidadoresBaixarEstoqueEGerarIdsSequenciais() {
        Evento evento = new Evento(1L, "Rock Concert", "São Paulo", LocalDateTime.now().plusDays(10));
        Lote lote = new Lote(2L, "Pista", new BigDecimal("150.50"), 10);
        evento.adicionarLote(lote);

        ReservaRequest request1 = new ReservaRequest(1L, 2L, 2, "11122233344");
        ReservaRequest request2 = new ReservaRequest(1L, 2L, 1, "55566677788");

        when(eventoService.buscarPorId(1L)).thenReturn(evento);

        PedidoResponse pedido1 = reservaService.reservar(request1);
        PedidoResponse pedido2 = reservaService.reservar(request2);

        assertEquals(1L, pedido1.id());
        assertEquals(1L, pedido1.eventoId());
        assertEquals(2L, pedido1.loteId());
        assertEquals("11122233344", pedido1.cpfComprador());
        assertEquals(2, pedido1.quantidade());
        assertEquals(0, new BigDecimal("301.00").compareTo(pedido1.valorTotal()));
        assertNotNull(pedido1.criadoEm());

        assertEquals(2L, pedido2.id());
        assertEquals(0, new BigDecimal("150.50").compareTo(pedido2.valorTotal()));
        assertEquals(7, lote.getQuantidadeDisponivel());

        verify(validador1).validar(evento, lote, request1);
        verify(validador2).validar(evento, lote, request1);
        verify(validador1).validar(evento, lote, request2);
        verify(validador2).validar(evento, lote, request2);
    }

    @Test
    void devePropagarExcecaoQuandoEventoNaoForEncontrado() {
        ReservaRequest request = new ReservaRequest(99L, 1L, 1, "12345678900");
        when(eventoService.buscarPorId(99L)).thenThrow(new EventoNaoEncontradoException(99L));

        assertThrows(EventoNaoEncontradoException.class, () -> reservaService.reservar(request));

        verifyNoInteractions(validador1, validador2);
    }

    @Test
    void devePropagarExcecaoQuandoLoteNaoForEncontrado() {
        Evento evento = new Evento(1L, "Show", "São Paulo", LocalDateTime.now().plusDays(5));
        ReservaRequest request = new ReservaRequest(1L, 999L, 1, "12345678900");
        when(eventoService.buscarPorId(1L)).thenReturn(evento);

        assertThrows(LoteNaoEncontradoException.class, () -> reservaService.reservar(request));

        verifyNoInteractions(validador1, validador2);
    }

    @Test
    void naoDeveBaixarEstoqueNemChamarProximoValidadorQuandoValidadorFalhar() {
        Evento evento = new Evento(1L, "Show", "São Paulo", LocalDateTime.now().plusDays(5));
        Lote lote = new Lote(2L, "Pista", new BigDecimal("100.00"), 10);
        evento.adicionarLote(lote);
        ReservaRequest request = new ReservaRequest(1L, 2L, 4, "12345678900");

        when(eventoService.buscarPorId(1L)).thenReturn(evento);
        doThrow(new RegraDeNegocioException("Limite excedido"))
                .when(validador1).validar(evento, lote, request);

        RegraDeNegocioException ex = assertThrows(
                RegraDeNegocioException.class,
                () -> reservaService.reservar(request)
        );

        assertEquals("Limite excedido", ex.getMessage());
        assertEquals(10, lote.getQuantidadeDisponivel());
        verifyNoInteractions(validador2);
    }
}
