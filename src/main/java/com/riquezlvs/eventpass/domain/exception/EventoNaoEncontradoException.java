package com.riquezlvs.eventpass.domain.exception;

public class EventoNaoEncontradoException extends RuntimeException{
    public EventoNaoEncontradoException(Long id) {
        super("Evento não encontrado com o ID: " + id);
    }
}
