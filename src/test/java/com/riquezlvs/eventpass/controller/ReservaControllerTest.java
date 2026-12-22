package com.riquezlvs.eventpass.controller;

import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.domain.exception.LoteNaoEncontradoException;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import com.riquezlvs.eventpass.dto.PedidoResponse;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import com.riquezlvs.eventpass.service.ReservaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservaService reservaService;

    @Test
    void deveReservarIngressoERetornar201() throws Exception {
        ReservaRequest request = new ReservaRequest(1L, 2L, 2, "12345678900");
        PedidoResponse response = new PedidoResponse(
                10L,
                1L,
                2L,
                "12345678900",
                2,
                new BigDecimal("300.00"),
                LocalDateTime.now().withNano(0)
        );

        when(reservaService.reservar(any(ReservaRequest.class))).thenReturn(response);

        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.eventoId").value(1))
                .andExpect(jsonPath("$.loteId").value(2))
                .andExpect(jsonPath("$.cpfComprador").value("12345678900"))
                .andExpect(jsonPath("$.quantidade").value(2))
                .andExpect(jsonPath("$.valorTotal").value(300.00));
    }

    @Test
    void deveRetornar400QuandoReservaRequestForInvalido() throws Exception {
        ReservaRequest requestInvalido = new ReservaRequest(null, null, 0, "");

        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"))
                .andExpect(jsonPath("$.caminho").value("/reservas"))
                .andExpect(jsonPath("$.campos").isArray())
                .andExpect(jsonPath("$.campos").isNotEmpty());
    }

    @Test
    void deveRetornar409QuandoLoteEstiverEsgotado() throws Exception {
        ReservaRequest request = new ReservaRequest(1L, 2L, 2, "12345678900");
        when(reservaService.reservar(any(ReservaRequest.class)))
                .thenThrow(new LoteEsgotadoException("Estoque insuficiente no lote: Pista"));

        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").value("Conflito de estoque"))
                .andExpect(jsonPath("$.mensagem").value("Estoque insuficiente no lote: Pista"));
    }

    @Test
    void deveRetornar422QuandoRegraDeNegocioForViolada() throws Exception {
        ReservaRequest request = new ReservaRequest(1L, 2L, 4, "12345678900");
        when(reservaService.reservar(any(ReservaRequest.class)))
                .thenThrow(new RegraDeNegocioException("Quantidade solicitada (4) excede o limite máximo de 3 ingressos por reserva."));

        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.erro").value("Regra de negócio violada"));
    }

    @Test
    void deveRetornar404QuandoLoteNaoForEncontrado() throws Exception {
        ReservaRequest request = new ReservaRequest(1L, 99L, 1, "12345678900");
        when(reservaService.reservar(any(ReservaRequest.class)))
                .thenThrow(new LoteNaoEncontradoException("Não foi possivel encontrar o lote: Show"));

        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Lote não foi encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Não foi possivel encontrar o lote: Show"));
    }
}
