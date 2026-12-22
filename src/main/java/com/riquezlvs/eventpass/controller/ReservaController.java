package com.riquezlvs.eventpass.controller;

import com.riquezlvs.eventpass.domain.Pedido;
import com.riquezlvs.eventpass.dto.PedidoResponse;
import com.riquezlvs.eventpass.dto.ReservaRequest;
import com.riquezlvs.eventpass.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> reservar(@RequestBody @Valid ReservaRequest request){
        PedidoResponse response = reservaService.reservar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
