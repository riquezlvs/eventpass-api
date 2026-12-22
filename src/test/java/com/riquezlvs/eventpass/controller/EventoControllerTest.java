package com.riquezlvs.eventpass.controller;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import com.riquezlvs.eventpass.domain.exception.EventoNaoEncontradoException;
import com.riquezlvs.eventpass.dto.CriarEventoRequest;
import com.riquezlvs.eventpass.dto.CriarLoteRequest;
import com.riquezlvs.eventpass.dto.EventoResponse;
import com.riquezlvs.eventpass.dto.LoteResponse;
import com.riquezlvs.eventpass.dto.MetricasEventoResponse;
import com.riquezlvs.eventpass.service.EventoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventoController.class)
class EventoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EventoService eventoService;

    @Test
    void deveCadastrarEventoERetornar201() throws Exception {
        LocalDateTime dataHora = LocalDateTime.now().plusDays(10).withNano(0);
        CriarEventoRequest request = new CriarEventoRequest("Rock in Rio", "Rio de Janeiro", dataHora, null);
        EventoResponse response = new EventoResponse(1L, "Rock in Rio", "Rio de Janeiro", dataHora);

        when(eventoService.cadastrar(any(CriarEventoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Rock in Rio"))
                .andExpect(jsonPath("$.cidade").value("Rio de Janeiro"));
    }

    @Test
    void deveRetornar400QuandoCriarEventoRequestForInvalido() throws Exception {
        CriarEventoRequest requestInvalido = new CriarEventoRequest("", "", LocalDateTime.now().minusDays(1), null);

        mockMvc.perform(post("/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.caminho").value("/eventos"))
                .andExpect(jsonPath("$.campos").isArray())
                .andExpect(jsonPath("$.campos").isNotEmpty());
    }

    @Test
    void deveBuscarEventoPorIdERetornar200() throws Exception {
        LocalDateTime dataHora = LocalDateTime.now().plusDays(5).withNano(0);
        Evento evento = new Evento(1L, "Tech Summit", "São Paulo", dataHora);

        when(eventoService.buscarPorId(1L)).thenReturn(evento);

        mockMvc.perform(get("/eventos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Tech Summit"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"));
    }

    @Test
    void deveRetornar404QuandoEventoNaoForEncontrado() throws Exception {
        when(eventoService.buscarPorId(99L)).thenThrow(new EventoNaoEncontradoException(99L));

        mockMvc.perform(get("/eventos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Evento não encontrado com o ID: 99"))
                .andExpect(jsonPath("$.caminho").value("/eventos/99"));
    }

    @Test
    void deveListarEventosFuturosSemEFiltroDeCidade() throws Exception {
        LocalDateTime data = LocalDateTime.now().plusDays(3).withNano(0);
        List<EventoResponse> eventos = List.of(new EventoResponse(1L, "Show", "Curitiba", data));

        when(eventoService.listarFuturos(null)).thenReturn(eventos);
        when(eventoService.listarFuturos("Curitiba")).thenReturn(eventos);

        mockMvc.perform(get("/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Show"));

        mockMvc.perform(get("/eventos").param("cidade", "Curitiba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cidade").value("Curitiba"));
    }

    @Test
    void deveBuscarMetricasDoEventoERetornar200() throws Exception {
        when(eventoService.calcularMetricas(1L))
                .thenReturn(new MetricasEventoResponse(30, new BigDecimal("4500.00")));

        mockMvc.perform(get("/eventos/1/metricas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingressosDisponivel").value(30))
                .andExpect(jsonPath("$.faturamentoPotencial").value(4500.00));
    }

    @Test
    void deveAdicionarLoteAoEventoERetornar201() throws Exception {
        CriarLoteRequest request = new CriarLoteRequest("VIP", new BigDecimal("200.00"), 50);
        LoteResponse response = new LoteResponse(10L, "VIP", new BigDecimal("200.00"), 50, 50);

        when(eventoService.cadastrarLote(eq(1L), any(CriarLoteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/eventos/1/lotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nome").value("VIP"))
                .andExpect(jsonPath("$.quantidadeTotal").value(50))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(50));
    }

    @Test
    void deveRetornar422AoAdicionarLoteEmEventoEncerrado() throws Exception {
        CriarLoteRequest request = new CriarLoteRequest("VIP", new BigDecimal("200.00"), 50);
        when(eventoService.cadastrarLote(eq(1L), any(CriarLoteRequest.class)))
                .thenThrow(new EventoEncerradoException("Evento já encerrado."));

        mockMvc.perform(post("/eventos/1/lotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.erro").value("Evento encerrado"))
                .andExpect(jsonPath("$.mensagem").value("Evento já encerrado."));
    }
}
