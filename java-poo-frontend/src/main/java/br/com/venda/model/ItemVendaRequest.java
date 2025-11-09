package br.com.venda.model;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;

/**
 * DTO para enviar um item de venda para a API.
 */
public record ItemVendaRequest(
        @SerializedName("produtoId") Long produtoId,
        @SerializedName("quantidade") BigDecimal quantidade
) {
}