package com.riquezlvs.eventpass.controller.exception;

import com.riquezlvs.eventpass.domain.exception.*;
import com.riquezlvs.eventpass.dto.ApiErrorResponse;
import com.riquezlvs.eventpass.dto.CampoInvalido;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EventoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleEventoNaoEncontrado(
            EventoNaoEncontradoException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(LoteEsgotadoException.class)
    public ResponseEntity<ApiErrorResponse> handleLoteEsgotado(
            LoteEsgotadoException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflito de estoque", ex.getMessage(), request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleRegraDeNegocio(
            RegraDeNegocioException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<CampoInvalido> campos = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> new CampoInvalido(erro.getField(), erro.getDefaultMessage()))
                .toList();

        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Erro de validação", "Um ou mais campos estão inválidos", request, campos);
    }

    @ExceptionHandler(EventoEncerradoException.class)
    public ResponseEntity<ApiErrorResponse> handleEventoEncerrado(
            EventoEncerradoException ex,
            HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNPROCESSABLE_CONTENT, "Evento encerrado", ex.getMessage(), request);
    }

    @ExceptionHandler(LoteNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleLoteNaoEncontrado(
            LoteNaoEncontradoException ex,
            HttpServletRequest request
    ){
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Lote não foi encontrado", ex.getMessage(), request);
    }

    // Sobrecarga para erros sem lista de campos (404, 409, 422)
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request) {
        return buildErrorResponse(status, erro, mensagem, request, null);
    }

    // Método principal que centraliza a montagem do contrato de erro
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request,
            List<CampoInvalido> campos) {

        ApiErrorResponse body = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                request.getRequestURI(),
                campos
        );

        return ResponseEntity.status(status).body(body);
    }
}