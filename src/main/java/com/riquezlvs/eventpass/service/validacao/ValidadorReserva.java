package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.dto.ReservaRequest;

public interface ValidadorReserva {
    void validar(Evento evento, Lote lote, ReservaRequest request);
}
