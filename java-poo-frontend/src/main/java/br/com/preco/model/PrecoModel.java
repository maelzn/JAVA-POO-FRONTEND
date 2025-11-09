package br.com.preco.model;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo (ou DTO) para representar os dados de Preco na camada de visão (Swing).
 */
public class PrecoModel {

    @SerializedName("id")
    private Long id;

    @SerializedName("produtoId")
    private Long produtoId;

    @SerializedName("nomeProduto")
    private String nomeProduto;

    @SerializedName("referenciaProduto")
    private String referenciaProduto;

    @SerializedName("valor")
    private BigDecimal valor;

    @SerializedName("dataVigencia")
    private LocalDate dataVigencia;

    // Construtor padrão
    public PrecoModel() {
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getReferenciaProduto() { return referenciaProduto; }
    public void setReferenciaProduto(String referenciaProduto) { this.referenciaProduto = referenciaProduto; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getDataVigencia() { return dataVigencia; }
    public void setDataVigencia(LocalDate dataVigencia) { this.dataVigencia = dataVigencia; }

    @Override
    public String toString() {
        return "Preço: " + valor + " (" + (nomeProduto != null ? nomeProduto : "N/A") + ")";
    }
}