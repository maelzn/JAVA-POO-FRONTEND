package br.com.common.http;

import br.com.auth.session.SessionManager;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * Fornece uma instância centralizada e configurada do OkHttpClient.
 * Inclui um interceptor para adicionar o token de autenticação em todas as requisições.
 */
public class ApiClient {

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new AuthInterceptor())
            .build();

    public static OkHttpClient getClient() {
        return client;
    }

    private static class AuthInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request.Builder requestBuilder = chain.request().newBuilder();
            String token = SessionManager.getInstance().getToken();
            if (token != null && !token.isBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer " + token);
            }
            return chain.proceed(requestBuilder.build());
        }
    }
}