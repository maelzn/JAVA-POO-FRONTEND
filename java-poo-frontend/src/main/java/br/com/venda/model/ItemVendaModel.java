package br.com.venda.model;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;

public class ItemVendaModel {

    @SerializedName("id")
    private Long id;
    @SerializedName("produtoId")
    private Long produtoId;
    @SerializedName("nomeProduto")
    private String nomeProduto;
    @SerializedName("referenciaProduto")
    private String referenciaProduto;
    @SerializedName("quantidade")
    private BigDecimal quantidade;
    @SerializedName("precoUnitario")
    private BigDecimal precoUnitario;
    @SerializedName("subtotal")
    private BigDecimal subtotal;

    // Getters
    public Long getId() { return id; }

    public Long getProdutoId() { return produtoId; }

    public String getNomeProduto() { return nomeProduto; }

    public String getReferenciaProduto() { return referenciaProduto; }

    public BigDecimal getQuantidade() { return quantidade; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }

    public BigDecimal getSubtotal() { return subtotal; }

    @Override
    public String toString() {
        return nomeProduto + " (Qtd: " + quantidade + ")";
    }
}