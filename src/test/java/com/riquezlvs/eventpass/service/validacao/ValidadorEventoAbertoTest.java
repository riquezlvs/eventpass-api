package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorEventoAbertoTest {

    private final ValidadorEventoAberto validador = new ValidadorEventoAberto();

    @Test
    void devePermitirQuandoEventoEstiverNoFuturo() {
        Evento evento = new Evento(1L, "Festival", "Curitiba", LocalDateTime.now().plusDays(1));
        Lote lote = new Lote(1L, "Pista", BigDecimal.TEN, 10);
        ReservaRequest request = new ReservaRequest(1L, 1L, 1, "12345678900");

        assertDoesNotThrow(() -> validador.validar(evento, lote, request));
    }

    @Test
    void deveLancarEventoEncerradoExceptionQuandoEventoEstiverNoPassado() {
        Evento evento = new Evento(1L, "Festival", "Curitiba", LocalDateTime.now().minusMinutes(5));
        Lote lote = new Lote(1L, "Pista", BigDecimal.TEN, 10);
        ReservaRequest request = new ReservaRequest(1L, 1L, 1, "12345678900");

        EventoEncerradoException ex = assertThrows(
                EventoEncerradoException.class,
                () -> validador.validar(evento, lote, request)
        );

        assertEquals("Evento já encerrado.", ex.getMessage());
    }
}
