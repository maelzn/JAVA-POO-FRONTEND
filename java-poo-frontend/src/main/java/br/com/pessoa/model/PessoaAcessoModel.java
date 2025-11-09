package br.com.pessoa.model;

import br.com.pessoa.enums.TipoAcesso;
import com.google.gson.annotations.SerializedName;

public class PessoaAcessoModel {

    @SerializedName("id")
    private Long id;

    @SerializedName("usuario")
    private String usuario;

    // Usado apenas para ENVIAR a senha. Não será preenchido ao receber.
    @SerializedName("senha")
    private String senha;

    @SerializedName("tipoAcesso")
    private TipoAcesso tipoAcesso;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public TipoAcesso getTipoAcesso() { return tipoAcesso; }
    public void setTipoAcesso(TipoAcesso tipoAcesso) { this.tipoAcesso = tipoAcesso; }
}