package com.riquezlvs.eventpass.service;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.Pedido;
import com.riquezlvs.eventpass.dto.PedidoResponse;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import com.riquezlvs.eventpass.service.validacao.ValidadorReserva;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReservaService {
    private final List<Pedido> pedidos = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);


    private final EventoService eventoService;
    private final List<ValidadorReserva> validadores;

    public ReservaService(EventoService eventoService, List<ValidadorReserva> validadores) {
        this.eventoService = eventoService;
        this.validadores = validadores;
    }

    public PedidoResponse reservar(ReservaRequest request){
        Evento evento = eventoService.buscarPorId(request.eventoId());
        Lote lote = evento.buscarLotePorId(request.loteId());
        validadores.forEach(v -> v.validar(evento, lote, request));
        lote.baixarEstoque(request.quantidade());
        Pedido pedido = new Pedido(
                geradorId.getAndIncrement(),
                request.eventoId(),
                request.loteId(),
                request.cpfComprador(),
                request.quantidade(),
                lote.getPreco().multiply(BigDecimal.valueOf(request.quantidade())),
                LocalDateTime.now()
        );
        pedidos.add(pedido);
        return PedidoResponse.from(pedido);
    }
}


