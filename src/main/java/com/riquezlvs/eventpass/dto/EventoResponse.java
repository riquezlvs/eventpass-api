package com.riquezlvs.eventpass.dto;

import com.riquezlvs.eventpass.domain.Evento;

import java.time.LocalDateTime;

public record EventoResponse(
        Long id,
        String nome,
        String cidade,
        LocalDateTime dataHora
) {
    public static EventoResponse from(Evento evento) {
        return new EventoResponse(
                evento.getId(),
                evento.getNome(),
                evento.getCidade(),
                evento.getDataHora()
        );
    }
}
