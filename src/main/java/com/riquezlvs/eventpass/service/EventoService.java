package com.riquezlvs.eventpass.service;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.domain.Lote;
import com.riquezlvs.eventpass.domain.exception.EventoNaoEncontradoException;
import com.riquezlvs.eventpass.dto.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EventoService {
    private final List<Evento> eventos = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);
    private final AtomicLong geradorIdLote = new AtomicLong(1);


    public EventoResponse cadastrar(CriarEventoRequest request){
        Long novoId = geradorId.getAndIncrement();

        Evento evento = new Evento(
                novoId,
                request.nome(),
                request.cidade(),
                request.dataHora()
        );

        eventos.add(evento);

        return EventoResponse.from(evento);
    }

    public LoteResponse cadastrarLote(Long eventoId, CriarLoteRequest request){
        Evento evento = buscarPorId(eventoId);
        evento.validarSeEstaAberto();

        Lote lote = new Lote(
                geradorIdLote.getAndIncrement(),
                request.nome(),
                request.preco(),
                request.quantidadeTotal()
        );
        evento.adicionarLote(lote);

        return LoteResponse.from(lote);
    }

    public Evento buscarPorId(Long eventoId){
        return eventos.stream()
                .filter(e -> e.getId().equals(eventoId))
                .findFirst()
                .orElseThrow(() -> new EventoNaoEncontradoException(eventoId));
    }

    public List<EventoResponse> listarFuturos(String cidade) {
        LocalDateTime agora = LocalDateTime.now();

        return eventos.stream()
                .filter(e -> e.getDataHora().isAfter(agora))
                .filter(e -> cidade == null || cidade.isBlank() || e.getCidade().equalsIgnoreCase(cidade))
                .sorted(Comparator.comparing(Evento::getDataHora))
                .map(EventoResponse::from)
                .toList();
    }

    public MetricasEventoResponse calcularMetricas(Long eventoId){
        Evento evento = buscarPorId(eventoId);
        List<Lote> lotes = evento.getLotes();

        int ingressosDisponiveis = lotes.stream()
                .mapToInt(Lote::getQuantidadeDisponivel)
                .sum();

        BigDecimal faturamentoPotencial = lotes.stream()
                .map(l -> l.getPreco().multiply(BigDecimal.valueOf(l.getQuantidadeDisponivel())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new MetricasEventoResponse(ingressosDisponiveis, faturamentoPotencial);
    }

}
