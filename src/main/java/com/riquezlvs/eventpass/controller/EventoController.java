package com.riquezlvs.eventpass.controller;

import com.riquezlvs.eventpass.domain.Evento;
import com.riquezlvs.eventpass.dto.*;
import com.riquezlvs.eventpass.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping
    public ResponseEntity<EventoResponse> cadastrar(@RequestBody @Valid CriarEventoRequest request){
        EventoResponse response = eventoService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventoResponse> buscarId(@PathVariable Long id){
        Evento evento = eventoService.buscarPorId(id);
        return ResponseEntity.ok(EventoResponse.from(evento));
    }

    @GetMapping
    public ResponseEntity<List<EventoResponse>> listar(
            @RequestParam(required = false) String cidade) {
        return ResponseEntity.ok(eventoService.listarFuturos(cidade));
    }

    @GetMapping("/{id}/metricas")
    public ResponseEntity<MetricasEventoResponse> buscarMetricas(@PathVariable Long id){
        return ResponseEntity.ok(eventoService.calcularMetricas(id));
    }

    @PostMapping("/{id}/lotes")
    public ResponseEntity<LoteResponse> adicionarLote(@PathVariable Long id, @RequestBody @Valid CriarLoteRequest request){
        LoteResponse response = eventoService.cadastrarLote(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
