package br.com.auth.session;

import br.com.auth.dto.LoginResponse;

/**
 * Gerencia a sessão do usuário logado (Singleton).
 * Armazena o token e os dados do usuário de forma global na aplicação.
 */
public class SessionManager {

    private static SessionManager instance;
    private LoginResponse currentUser;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(LoginResponse user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public String getToken() {
        if (currentUser != null && currentUser.getToken() != null) {
            return currentUser.getToken();
        }
        return null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public LoginResponse getCurrentUser() {
        return currentUser;
    }
}