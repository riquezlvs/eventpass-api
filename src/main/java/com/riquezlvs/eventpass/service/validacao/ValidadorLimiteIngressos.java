package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.springframework.stereotype.Component;

@Component
public class ValidadorLimiteIngressos implements ValidadorReserva {
    private static final int LIMITE_MAXIMO = 3;

    @Override
    public void validar(Evento evento, Lote lote, ReservaRequest request) {
        if (request.quantidade() > LIMITE_MAXIMO) {
            throw new RegraDeNegocioException(
                    "Quantidade solicitada (" + request.quantidade() + ") excede o limite máximo de " + LIMITE_MAXIMO + " ingressos por reserva."
            );
        }
    }
}
