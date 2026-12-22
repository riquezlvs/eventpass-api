package com.riquezlvs.eventpass.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void criarEventoRequestValidoNaoDeveTerViolacoes() {
        CriarEventoRequest request = new CriarEventoRequest(
                "Spring Summit",
                "São Paulo",
                LocalDateTime.now().plusDays(15),
                null
        );

        Set<ConstraintViolation<CriarEventoRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void criarEventoRequestInvalidoDeveReportarViolacoes() {
        CriarEventoRequest request = new CriarEventoRequest(
                "   ",
                "",
                LocalDateTime.now().minusDays(1),
                null
        );

        Set<ConstraintViolation<CriarEventoRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("nome")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cidade")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("dataHora")));
    }

    @Test
    void criarLoteRequestValidoNaoDeveTerViolacoes() {
        CriarLoteRequest request = new CriarLoteRequest("Lote 1", BigDecimal.TEN, 0);

        Set<ConstraintViolation<CriarLoteRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void criarLoteRequestInvalidoDeveReportarViolacoes() {
        CriarLoteRequest request = new CriarLoteRequest("", null, -5);

        Set<ConstraintViolation<CriarLoteRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("nome")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("preco")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("quantidadeTotal")));
    }

    @Test
    void reservaRequestValidoNaoDeveTerViolacoes() {
        ReservaRequest request = new ReservaRequest(1L, 2L, 1, "12345678900");

        Set<ConstraintViolation<ReservaRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void reservaRequestInvalidoDeveReportarViolacoes() {
        ReservaRequest request = new ReservaRequest(null, null, 0, "  ");

        Set<ConstraintViolation<ReservaRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eventoId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("loteId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("quantidade")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cpfComprador")));
    }
}
