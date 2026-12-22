package com.riquezlvs.eventpass.domain.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DomainExceptionsTest {

    @Test
    void eventoEncerradoExceptionDevePreservarMensagem() {
        EventoEncerradoException ex = new EventoEncerradoException("Evento encerrado");
        assertEquals("Evento encerrado", ex.getMessage());
    }

    @Test
    void eventoNaoEncontradoExceptionDeveFormatarMensagemComId() {
        EventoNaoEncontradoException ex = new EventoNaoEncontradoException(42L);
        assertEquals("Evento não encontrado com o ID: 42", ex.getMessage());
    }

    @Test
    void loteEsgotadoExceptionDeveTerMensagemPadraoECustomizada() {
        LoteEsgotadoException padrao = new LoteEsgotadoException();
        LoteEsgotadoException customizada = new LoteEsgotadoException("Sem vagas");

        assertEquals("Estoque insuficiente no lote", padrao.getMessage());
        assertEquals("Sem vagas", customizada.getMessage());
    }

    @Test
    void loteNaoEncontradoExceptionDevePreservarMensagem() {
        LoteNaoEncontradoException ex = new LoteNaoEncontradoException("Lote inválido");
        assertEquals("Lote inválido", ex.getMessage());
    }

    @Test
    void regraDeNegocioExceptionDevePreservarMensagem() {
        RegraDeNegocioException ex = new RegraDeNegocioException("Regra violada");
        assertEquals("Regra violada", ex.getMessage());
    }
}
