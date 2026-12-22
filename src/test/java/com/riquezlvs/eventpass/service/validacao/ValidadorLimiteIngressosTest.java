package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorLimiteIngressosTest {

    private final ValidadorLimiteIngressos validador = new ValidadorLimiteIngressos();

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void devePermitirAteTresIngressosPorReserva(int quantidade) {
        Evento evento = new Evento(1L, "Show", "Salvador", LocalDateTime.now().plusDays(2));
        Lote lote = new Lote(1L, "Pista", BigDecimal.TEN, 20);
        ReservaRequest request = new ReservaRequest(1L, 1L, quantidade, "12345678900");

        assertDoesNotThrow(() -> validador.validar(evento, lote, request));
    }

    @Test
    void deveLancarRegraDeNegocioExceptionQuandoQuantidadeExcederTresIngressos() {
        Evento evento = new Evento(1L, "Show", "Salvador", LocalDateTime.now().plusDays(2));
        Lote lote = new Lote(1L, "Pista", BigDecimal.TEN, 20);
        ReservaRequest request = new ReservaRequest(1L, 1L, 4, "12345678900");

        RegraDeNegocioException ex = assertThrows(
                RegraDeNegocioException.class,
                () -> validador.validar(evento, lote, request)
        );

        assertEquals(
                "Quantidade solicitada (4) excede o limite máximo de 3 ingressos por reserva.",
                ex.getMessage()
        );
    }
}
