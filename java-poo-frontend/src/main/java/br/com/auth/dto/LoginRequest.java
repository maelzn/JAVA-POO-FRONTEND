package br.com.auth.dto;

/**
 * DTO para enviar as credenciais de login para a API.
 */
public record LoginRequest(String usuario, String senha) {
}