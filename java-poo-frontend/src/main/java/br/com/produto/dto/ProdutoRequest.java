package br.com.produto.dto;

import br.com.produto.enums.TipoProduto;
import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;

/**
 * DTO para enviar os dados de um novo produto ou de uma atualização para a API.
 * Garante que o JSON enviado ao backend tenha a estrutura correta.
 */
public record ProdutoRequest(
        @SerializedName("nome") String nome,
        @SerializedName("referencia") String referencia,
        @SerializedName("fornecedor") String fornecedor,
        @SerializedName("marca") String marca,
        @SerializedName("categoria") TipoProduto categoria,
        @SerializedName("quantidadeMinima") BigDecimal quantidadeMinima
) {
}
