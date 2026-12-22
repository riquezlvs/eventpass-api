package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorEstoqueDisponivelTest {

    private final ValidadorEstoqueDisponivel validador = new ValidadorEstoqueDisponivel();

    @Test
    void devePermitirQuandoQuantidadeForMenorOuIgualAoEstoqueDisponivel() {
        Evento evento = new Evento(1L, "Show", "São Paulo", LocalDateTime.now().plusDays(5));
        Lote lote = new Lote(1L, "Pista", new BigDecimal("100.00"), 3);

        assertDoesNotThrow(() -> validador.validar(evento, lote, new ReservaRequest(1L, 1L, 2, "12345678900")));
        assertDoesNotThrow(() -> validador.validar(evento, lote, new ReservaRequest(1L, 1L, 3, "12345678900")));
    }

    @Test
    void deveLancarLoteEsgotadoExceptionQuandoQuantidadeExcederEstoqueDisponivel() {
        Evento evento = new Evento(1L, "Show", "São Paulo", LocalDateTime.now().plusDays(5));
        Lote lote = new Lote(1L, "VIP", new BigDecimal("250.00"), 2);
        ReservaRequest request = new ReservaRequest(1L, 1L, 3, "12345678900");

        LoteEsgotadoException ex = assertThrows(
                LoteEsgotadoException.class,
                () -> validador.validar(evento, lote, request)
        );

        assertEquals("Estoque insuficiente no lote: VIP", ex.getMessage());
    }
}
