package com.riquezlvs.eventpass.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Evento {
    private Long id;
    private String nome;
    private String cidade;
    private LocalDateTime dataHora;
    private List<Lote> lotes;

}
