package com.riquezlvs.eventpass.domain;

import com.riquezlvs.eventpass.domain.exception.LoteEsgotadoException;
import com.riquezlvs.eventpass.domain.exception.RegraDeNegocioException;

import java.math.BigDecimal;

public class Lote {
    private Long id;
    private String nome;
    private BigDecimal preco;
    private int quantidadeTotal;

    private int quantidadeDisponivel;

    public Lote(Long id, String nome, BigDecimal preco, int quantidadeTotal) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeTotal;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public int getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public void baixarEstoque(int quantidade){
        if (quantidade <= 0){
            throw new RegraDeNegocioException("Quantidade deve ser maior que zero");
        }
        if (quantidade > this.quantidadeDisponivel){
            throw new LoteEsgotadoException("Estoque insuficiente no lote " + this.nome);
        }
        this.quantidadeDisponivel -= quantidade;
    }
}
