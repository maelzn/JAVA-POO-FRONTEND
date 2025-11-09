package br.com.auth.dto;

import br.com.pessoa.enums.TipoAcesso;
import com.google.gson.annotations.SerializedName;

/**
 * DTO para receber os dados do usuário após um login bem-sucedido.
 */
public class LoginResponse {

    @SerializedName("id")
    private Long id;

    @SerializedName("nomeCompleto")
    private String nomeCompleto;

    @SerializedName("usuario")
    private String usuario;

    @SerializedName("tipoAcesso")
    private TipoAcesso tipoAcesso;

    @SerializedName("token")
    private String token;

    // Getters
    public Long getId() { return id; }

    public String getNomeCompleto() { return nomeCompleto; }

    public String getUsuario() { return usuario; }

    public TipoAcesso getTipoAcesso() { return tipoAcesso; }

    public String getToken() { return token; }
}