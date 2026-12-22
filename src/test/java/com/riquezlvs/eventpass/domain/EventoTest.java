package com.riquezlvs.eventpass.domain;

import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import com.riquezlvs.eventpass.domain.exception.LoteNaoEncontradoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {

    @Test
    void deveCriarEventoComDadosEListaDeLotesVazia() {
        LocalDateTime dataHora = LocalDateTime.now().plusDays(10);
        Evento evento = new Evento(1L, "Rock Festival", "São Paulo", dataHora);

        assertEquals(1L, evento.getId());
        assertEquals("Rock Festival", evento.getNome());
        assertEquals("São Paulo", evento.getCidade());
        assertEquals(dataHora, evento.getDataHora());
        assertNotNull(evento.getLotes());
        assertTrue(evento.getLotes().isEmpty());
    }

    @Test
    void validarSeEstaAbertoNaoDeveLancarExcecaoParaEventoFuturo() {
        Evento evento = new Evento(1L, "Tech Conf", "Curitiba", LocalDateTime.now().plusHours(2));

        assertDoesNotThrow(evento::validarSeEstaAberto);
    }

    @Test
    void validarSeEstaAbertoDeveLancarExcecaoParaEventoPassado() {
        Evento evento = new Evento(1L, "Tech Conf", "Curitiba", LocalDateTime.now().minusMinutes(1));

        EventoEncerradoException ex = assertThrows(EventoEncerradoException.class, evento::validarSeEstaAberto);
        assertEquals("Evento já encerrado.", ex.getMessage());
    }

    @Test
    void deveAdicionarLoteQuandoEventoEstiverAberto() {
        Evento evento = new Evento(1L, "Show", "Rio de Janeiro", LocalDateTime.now().plusDays(5));
        Lote lote = new Lote(10L, "Pista", new BigDecimal("150.00"), 100);

        evento.adicionarLote(lote);

        assertEquals(1, evento.getLotes().size());
        assertSame(lote, evento.getLotes().getFirst());
    }

    @Test
    void naoDeveAdicionarLoteQuandoEventoEstiverEncerrado() {
        Evento evento = new Evento(1L, "Show Passado", "Rio de Janeiro", LocalDateTime.now().minusDays(1));
        Lote lote = new Lote(10L, "Pista", new BigDecimal("150.00"), 100);

        assertThrows(EventoEncerradoException.class, () -> evento.adicionarLote(lote));
        assertTrue(evento.getLotes().isEmpty());
    }

    @Test
    void deveBuscarLotePorIdQuandoExistir() {
        Evento evento = new Evento(1L, "Show", "Belo Horizonte", LocalDateTime.now().plusDays(3));
        Lote lote1 = new Lote(1L, "Pista", new BigDecimal("100.00"), 50);
        Lote lote2 = new Lote(2L, "VIP", new BigDecimal("250.00"), 20);
        evento.adicionarLote(lote1);
        evento.adicionarLote(lote2);

        Lote encontrado = evento.buscarLotePorId(2L);

        assertSame(lote2, encontrado);
    }

    @Test
    void deveLancarExcecaoQuandoLoteNaoForEncontrado() {
        Evento evento = new Evento(1L, "Show", "Belo Horizonte", LocalDateTime.now().plusDays(3));
        evento.adicionarLote(new Lote(1L, "Pista", new BigDecimal("100.00"), 50));

        LoteNaoEncontradoException ex = assertThrows(
                LoteNaoEncontradoException.class,
                () -> evento.buscarLotePorId(99L)
        );

        assertEquals("Não foi possivel encontrar o lote: Show", ex.getMessage());
    }
}
