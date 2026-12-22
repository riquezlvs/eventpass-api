package com.riquezlvs.eventpass.service;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import com.riquezlvs.eventpass.domain.exception.EventoNaoEncontradoException;
import com.riquezlvs.eventpass.dto.CriarEventoRequest;
import com.riquezlvs.eventpass.dto.CriarLoteRequest;
import com.riquezlvs.eventpass.dto.EventoResponse;
import com.riquezlvs.eventpass.dto.LoteResponse;
import com.riquezlvs.eventpass.dto.MetricasEventoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventoServiceTest {

    private EventoService eventoService;

    @BeforeEach
    void setUp() {
        eventoService = new EventoService();
    }

    @Test
    void deveCadastrarEventosComIdsSequenciais() {
        LocalDateTime data1 = LocalDateTime.now().plusDays(5);
        LocalDateTime data2 = LocalDateTime.now().plusDays(10);

        EventoResponse resp1 = eventoService.cadastrar(new CriarEventoRequest("Evento 1", "São Paulo", data1, null));
        EventoResponse resp2 = eventoService.cadastrar(new CriarEventoRequest("Evento 2", "Rio de Janeiro", data2, null));

        assertEquals(1L, resp1.id());
        assertEquals("Evento 1", resp1.nome());
        assertEquals("São Paulo", resp1.cidade());
        assertEquals(data1, resp1.dataHora());

        assertEquals(2L, resp2.id());
        assertEquals("Evento 2", resp2.nome());
    }

    @Test
    void deveBuscarEventoPorIdQuandoExistir() {
        EventoResponse cadastrado = eventoService.cadastrar(
                new CriarEventoRequest("Conf Java", "Curitiba", LocalDateTime.now().plusDays(3), null)
        );

        Evento encontrado = eventoService.buscarPorId(cadastrado.id());

        assertEquals(cadastrado.id(), encontrado.getId());
        assertEquals("Conf Java", encontrado.getNome());
    }

    @Test
    void deveLancarEventoNaoEncontradoExceptionQuandoIdNaoExistir() {
        EventoNaoEncontradoException ex = assertThrows(
                EventoNaoEncontradoException.class,
                () -> eventoService.buscarPorId(999L)
        );

        assertEquals("Evento não encontrado com o ID: 999", ex.getMessage());
    }

    @Test
    void deveCadastrarLoteComIdsSequenciaisEmEventoAberto() {
        EventoResponse evento = eventoService.cadastrar(
                new CriarEventoRequest("Show", "Recife", LocalDateTime.now().plusDays(7), null)
        );

        LoteResponse lote1 = eventoService.cadastrarLote(
                evento.id(),
                new CriarLoteRequest("Pista", new BigDecimal("100.00"), 50)
        );
        LoteResponse lote2 = eventoService.cadastrarLote(
                evento.id(),
                new CriarLoteRequest("VIP", new BigDecimal("250.00"), 20)
        );

        assertEquals(1L, lote1.id());
        assertEquals("Pista", lote1.nome());
        assertEquals(new BigDecimal("100.00"), lote1.preco());
        assertEquals(50, lote1.quantidadeTotal());
        assertEquals(50, lote1.quantidadeDisponivel());

        assertEquals(2L, lote2.id());
        assertEquals(2, eventoService.buscarPorId(evento.id()).getLotes().size());
    }

    @Test
    void deveLancarEventoEncerradoExceptionAoCadastrarLoteEmEventoPassado() {
        EventoResponse evento = eventoService.cadastrar(
                new CriarEventoRequest("Evento Passado", "Recife", LocalDateTime.now().minusHours(1), null)
        );

        assertThrows(
                EventoEncerradoException.class,
                () -> eventoService.cadastrarLote(evento.id(), new CriarLoteRequest("Pista", BigDecimal.TEN, 10))
        );
    }

    @Test
    void deveLancarEventoNaoEncontradoExceptionAoCadastrarLoteEmEventoInexistente() {
        assertThrows(
                EventoNaoEncontradoException.class,
                () -> eventoService.cadastrarLote(123L, new CriarLoteRequest("Pista", BigDecimal.TEN, 10))
        );
    }

    @Test
    void listarFuturosDeveFiltrarPassadosEOrdenarPorDataHora() {
        LocalDateTime maisDistante = LocalDateTime.now().plusDays(20);
        LocalDateTime maisProximo = LocalDateTime.now().plusDays(2);
        LocalDateTime passado = LocalDateTime.now().minusDays(1);

        eventoService.cadastrar(new CriarEventoRequest("Futuro 2", "São Paulo", maisDistante, null));
        eventoService.cadastrar(new CriarEventoRequest("Passado", "São Paulo", passado, null));
        eventoService.cadastrar(new CriarEventoRequest("Futuro 1", "Curitiba", maisProximo, null));

        List<EventoResponse> semFiltro = eventoService.listarFuturos(null);
        List<EventoResponse> filtroBranco = eventoService.listarFuturos("   ");

        assertEquals(2, semFiltro.size());
        assertEquals("Futuro 1", semFiltro.get(0).nome());
        assertEquals("Futuro 2", semFiltro.get(1).nome());
        assertEquals(2, filtroBranco.size());
    }

    @Test
    void listarFuturosDeveFiltrarPorCidadeIgnorandoMaiusculasEMinusculas() {
        eventoService.cadastrar(new CriarEventoRequest("Evento SP 1", "São Paulo", LocalDateTime.now().plusDays(5), null));
        eventoService.cadastrar(new CriarEventoRequest("Evento RJ", "Rio de Janeiro", LocalDateTime.now().plusDays(3), null));
        eventoService.cadastrar(new CriarEventoRequest("Evento SP 2", "são paulo", LocalDateTime.now().plusDays(2), null));

        List<EventoResponse> resultado = eventoService.listarFuturos("SÃO PAULO");

        assertEquals(2, resultado.size());
        assertEquals("Evento SP 2", resultado.get(0).nome());
        assertEquals("Evento SP 1", resultado.get(1).nome());
    }

    @Test
    void calcularMetricasDeveRetornarZerosQuandoNaoHouverLotes() {
        EventoResponse evento = eventoService.cadastrar(
                new CriarEventoRequest("Sem Lotes", "Fortaleza", LocalDateTime.now().plusDays(4), null)
        );

        MetricasEventoResponse metricas = eventoService.calcularMetricas(evento.id());

        assertEquals(0, metricas.ingressosDisponivel());
        assertEquals(BigDecimal.ZERO, metricas.faturamentoPotencial());
    }

    @Test
    void calcularMetricasDeveSomarIngressosEFaturamentoPotencialConsiderandoEstoqueAtual() {
        EventoResponse eventoResp = eventoService.cadastrar(
                new CriarEventoRequest("Festival", "Porto Alegre", LocalDateTime.now().plusDays(10), null)
        );
        eventoService.cadastrarLote(eventoResp.id(), new CriarLoteRequest("Pista", new BigDecimal("100.00"), 10));
        eventoService.cadastrarLote(eventoResp.id(), new CriarLoteRequest("VIP", new BigDecimal("250.50"), 4));

        Evento evento = eventoService.buscarPorId(eventoResp.id());
        evento.buscarLotePorId(1L).baixarEstoque(3); // restam 7 * 100.00 = 700.00; VIP: 4 * 250.50 = 1002.00

        MetricasEventoResponse metricas = eventoService.calcularMetricas(eventoResp.id());

        assertEquals(11, metricas.ingressosDisponivel());
        assertEquals(0, new BigDecimal("1702.00").compareTo(metricas.faturamentoPotencial()));
    }

    @Test
    void calcularMetricasDeveLancarExcecaoParaEventoInexistente() {
        assertThrows(EventoNaoEncontradoException.class, () -> eventoService.calcularMetricas(404L));
    }
}
