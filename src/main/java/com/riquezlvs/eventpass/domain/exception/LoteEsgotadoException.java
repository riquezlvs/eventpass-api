package com.riquezlvs.eventpass.domain.exception;

public class LoteEsgotadoException extends RuntimeException {
    public LoteEsgotadoException() {
        super("Estoque insuficiente no lote");
    }

    public LoteEsgotadoException(String mensagem) {
        super(mensagem);
    }
}
