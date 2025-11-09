package br.com.venda.model;

import br.com.venda.enums.FormaPagamento;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * DTO para enviar os dados de uma nova venda para a API.
 */
public record VendaRequest(
        @SerializedName("clienteId") Long clienteId,
        @SerializedName("formaPagamento") FormaPagamento formaPagamento,
        @SerializedName("itens") List<ItemVendaRequest> itens
) {
}