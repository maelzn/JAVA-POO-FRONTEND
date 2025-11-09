package br.com.venda.model;

import br.com.venda.enums.FormaPagamento;
import br.com.venda.enums.SituacaoVenda;
import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VendaModel {

    @SerializedName("id")
    private Long id;
    @SerializedName("numeroNota")
    private Integer numeroNota;
    @SerializedName("dataHora")
    private LocalDateTime dataHora;
    @SerializedName("valorTotal")
    private BigDecimal valorTotal;
    @SerializedName("formaPagamento")
    private FormaPagamento formaPagamento;
    @SerializedName("situacaoVenda")
    private SituacaoVenda situacaoVenda;
    @SerializedName("clienteId")
    private Long clienteId;
    @SerializedName("nomeCliente")
    private String nomeCliente;
    @SerializedName("itens")
    private List<ItemVendaModel> itens;

    // Getters
    public Long getId() { return id; }

    public Integer getNumeroNota() { return numeroNota; }

    public LocalDateTime getDataHora() { return dataHora; }

    public BigDecimal getValorTotal() { return valorTotal; }

    public FormaPagamento getFormaPagamento() { return formaPagamento; }

    public SituacaoVenda getSituacaoVenda() { return situacaoVenda; }

    public Long getClienteId() { return clienteId; }

    public String getNomeCliente() { return nomeCliente; }

    public List<ItemVendaModel> getItens() { return itens; }

    @Override
    public String toString() {
        return "Venda #" + id + " - " + nomeCliente + " - " + valorTotal;
    }
}