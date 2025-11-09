package br.com.auth.service;

import br.com.auth.dto.LoginRequest;
import br.com.auth.dto.LoginResponse;
import br.com.common.exception.ApiServiceException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.*;

import java.io.IOException;

public class AuthService {

    private static final String BASE_URL = "http://localhost:8080/api/auth";
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new GsonBuilder().create();

    public LoginResponse login(LoginRequest loginRequest) throws IOException, ApiServiceException {
        String json = gson.toJson(loginRequest);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(BASE_URL + "/login")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // Se o erro for 401 ou 403 (credenciais inválidas), lança uma exceção específica.
                if (response.code() == 401 || response.code() == 403) {
                    throw new ApiServiceException("Usuário ou senha inválidos.", response.code());
                }
                throw new ApiServiceException("Falha no login.", response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : null;
            return gson.fromJson(responseBody, LoginResponse.class);
        }
    }
}