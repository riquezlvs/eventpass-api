package com.riquezlvs.eventpass.domain;

import com.riquezlvs.eventpass.domain.exception.EventoEncerradoException;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Evento {
    private Long id;
    private String nome;
    private String cidade;
    private LocalDateTime dataHora;
    private List<Lote> lotes = new ArrayList<>();

    public Evento(Long id, String nome, String cidade, LocalDateTime dataHora) {
        this.id = id;
        this.nome = nome;
        this.cidade = cidade;
        this.dataHora = dataHora;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCidade() {
        return cidade;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public List<Lote> getLotes() {
        return this.lotes;
    }

    public void adicionarLote(Lote lote) {
        validarSeEstaAberto();
        this.lotes.add(lote);
    }

    public void validarSeEstaAberto(){
        if (this.dataHora.isBefore(LocalDateTime.now())){
            throw new EventoEncerradoException("Evento já encerrado.");
        }
    }

}
