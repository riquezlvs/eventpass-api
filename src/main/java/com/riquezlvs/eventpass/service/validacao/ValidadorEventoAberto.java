package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.springframework.stereotype.Component;

@Component
public class ValidadorEventoAberto implements ValidadorReserva{
    @Override
    public void validar(Evento evento, Lote lote, ReservaRequest request) {
        evento.validarSeEstaAberto();
    }
}
