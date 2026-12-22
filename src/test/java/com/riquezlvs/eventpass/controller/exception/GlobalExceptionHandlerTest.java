package com.riquezlvs.eventpass.controller.exception;

import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import com.riquezlvs.eventpass.domain.exception.EventoNaoEncontradoException;
import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.domain.exception.LoteNaoEncontradoException;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import com.riquezlvs.eventpass.dto.ApiErrorResponse;
import com.riquezlvs.eventpass.dto.CampoInvalido;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private MockHttpServletRequest createRequest(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(uri);
        return request;
    }

    @Test
    void handleEventoNaoEncontradoDeveRetornar404() {
        ResponseEntity<ApiErrorResponse> response = handler.handleEventoNaoEncontrado(
                new EventoNaoEncontradoException(7L),
                createRequest("/eventos/7")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.status());
        assertEquals("Recurso não encontrado", body.erro());
        assertEquals("Evento não encontrado com o ID: 7", body.mensagem());
        assertEquals("/eventos/7", body.caminho());
        assertNull(body.campos());
        assertNotNull(body.timestamp());
    }

    @Test
    void handleLoteEsgotadoDeveRetornar409() {
        ResponseEntity<ApiErrorResponse> response = handler.handleLoteEsgotado(
                new LoteEsgotadoException("Estoque insuficiente"),
                createRequest("/reservas")
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(409, body.status());
        assertEquals("Conflito de estoque", body.erro());
        assertEquals("Estoque insuficiente", body.mensagem());
        assertEquals("/reservas", body.caminho());
        assertNull(body.campos());
    }

    @Test
    void handleRegraDeNegocioDeveRetornar422() {
        ResponseEntity<ApiErrorResponse> response = handler.handleRegraDeNegocio(
                new RegraDeNegocioException("Limite excedido"),
                createRequest("/reservas")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(422, body.status());
        assertEquals("Regra de negócio violada", body.erro());
        assertEquals("Limite excedido", body.mensagem());
        assertEquals("/reservas", body.caminho());
        assertNull(body.campos());
    }

    @Test
    void handleValidacaoDeveRetornar400ComListaDeCampos() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "nome", "não deve estar em branco"));
        bindingResult.addError(new FieldError("request", "cidade", "obrigatório"));

        Method dummyMethod = GlobalExceptionHandlerTest.class.getDeclaredMethod("handleValidacaoDeveRetornar400ComListaDeCampos");
        MethodParameter parameter = new MethodParameter(dummyMethod, -1);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        ResponseEntity<ApiErrorResponse> response = handler.handleValidacao(ex, createRequest("/eventos"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.status());
        assertEquals("Erro de validação", body.erro());
        assertEquals("Um ou mais campos estão inválidos", body.mensagem());
        assertEquals("/eventos", body.caminho());
        assertEquals(
                List.of(
                        new CampoInvalido("nome", "não deve estar em branco"),
                        new CampoInvalido("cidade", "obrigatório")
                ),
                body.campos()
        );
    }

    @Test
    void handleEventoEncerradoDeveRetornar422() {
        ResponseEntity<ApiErrorResponse> response = handler.handleEventoEncerrado(
                new EventoEncerradoException("Evento já encerrado."),
                createRequest("/eventos/1/lotes")
        );

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(422, body.status());
        assertEquals("Evento encerrado", body.erro());
        assertEquals("Evento já encerrado.", body.mensagem());
        assertEquals("/eventos/1/lotes", body.caminho());
        assertNull(body.campos());
    }

    @Test
    void handleLoteNaoEncontradoDeveRetornar404() {
        ResponseEntity<ApiErrorResponse> response = handler.handleLoteNaoEncontrado(
                new LoteNaoEncontradoException("Não foi possivel encontrar o lote: Show"),
                createRequest("/reservas")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.status());
        assertEquals("Lote não foi encontrado", body.erro());
        assertEquals("Não foi possivel encontrar o lote: Show", body.mensagem());
        assertEquals("/reservas", body.caminho());
        assertNull(body.campos());
    }
}
