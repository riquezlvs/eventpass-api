package com.riquezlvs.eventpass.domain;

import java.math.BigDecimal;

public class Lote {
    private Long id;
    private String nome;
    private BigDecimal preco;
    private int quantidadeTotal;
    private int quantidadeDisponivel;

    public void baixarEstoque(int quantidade){
        if (quantidade <= 0){
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (quantidade > this.quantidadeDisponivel){
            throw new IllegalArgumentException("Estoque insuficiente no lote");
        }
        this.quantidadeDisponivel -= quantidade;
    }
}
