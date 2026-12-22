package com.riquezlvs.eventpass.domain;

import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LoteTest {

    @Test
    void deveInicializarQuantidadeDisponivelIgualAQuantidadeTotal() {
        Lote lote = new Lote(1L, "VIP", new BigDecimal("300.00"), 50);

        assertEquals(1L, lote.getId());
        assertEquals("VIP", lote.getNome());
        assertEquals(new BigDecimal("300.00"), lote.getPreco());
        assertEquals(50, lote.getQuantidadeTotal());
        assertEquals(50, lote.getQuantidadeDisponivel());
    }

    @Test
    void deveBaixarEstoqueCorretamente() {
        Lote lote = new Lote(1L, "Pista", new BigDecimal("120.00"), 10);

        lote.baixarEstoque(3);

        assertEquals(7, lote.getQuantidadeDisponivel());
        assertEquals(10, lote.getQuantidadeTotal());
    }

    @Test
    void devePermitirBaixarTodoOEstoqueDisponivel() {
        Lote lote = new Lote(1L, "Pista", new BigDecimal("120.00"), 5);

        lote.baixarEstoque(5);

        assertEquals(0, lote.getQuantidadeDisponivel());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void deveLancarRegraDeNegocioExceptionQuandoQuantidadeForZeroOuNegativa(int quantidade) {
        Lote lote = new Lote(1L, "Pista", new BigDecimal("120.00"), 10);

        RegraDeNegocioException ex = assertThrows(
                RegraDeNegocioException.class,
                () -> lote.baixarEstoque(quantidade)
        );

        assertEquals("Quantidade deve ser maior que zero", ex.getMessage());
        assertEquals(10, lote.getQuantidadeDisponivel());
    }

    @Test
    void deveLancarLoteEsgotadoExceptionQuandoQuantidadeExcederDisponivel() {
        Lote lote = new Lote(1L, "Camarote", new BigDecimal("500.00"), 2);

        LoteEsgotadoException ex = assertThrows(
                LoteEsgotadoException.class,
                () -> lote.baixarEstoque(3)
        );

        assertEquals("Estoque insuficiente no lote Camarote", ex.getMessage());
        assertEquals(2, lote.getQuantidadeDisponivel());
    }
}
