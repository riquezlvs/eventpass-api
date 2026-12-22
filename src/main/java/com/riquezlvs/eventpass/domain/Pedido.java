package com.riquezlvs.eventpass.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pedido {
    private Long id;
    private Long EventoId;
    private Long loteId;
    private String cpfComprador;
    private int quantidade;
    private BigDecimal valorTotal;
    private LocalDateTime criadoEm;

    public Pedido(Long id, Long eventoId, Long loteId, String cpfComprador, int quantidade, BigDecimal valorTotal, LocalDateTime criadoEm) {
        this.id = id;
        this.EventoId = eventoId;
        this.loteId = loteId;
        this.cpfComprador = cpfComprador;
        this.quantidade = quantidade;
        this.valorTotal = valorTotal;
        this.criadoEm = criadoEm;
    }

    public Long getId() {
        return id;
    }

    public Long getEventoId() {
        return EventoId;
    }

    public Long getLoteId() {
        return loteId;
    }

    public String getCpfComprador() {
        return cpfComprador;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
