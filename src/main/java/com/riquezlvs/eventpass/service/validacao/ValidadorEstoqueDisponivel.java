package com.riquezlvs.eventpass.service.validacao;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import org.springframework.stereotype.Component;

@Component
public class ValidadorEstoqueDisponivel implements ValidadorReserva{
    @Override
    public void validar(Evento evento, Lote lote, ReservaRequest request) {
        if (request.quantidade() > lote.getQuantidadeDisponivel()){
            throw new LoteEsgotadoException("Estoque insuficiente no lote: " + lote.getNome());
        }
    }
}
