package br.com.app.service;

import br.com.app.model.DashboardMetricasModel;
import br.com.common.http.ApiClient;
import com.google.gson.Gson;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class DashboardService {

    private static final String BASE_URL = "http://localhost:8080/api/dashboard";
    private final OkHttpClient client = ApiClient.getClient();
    private final Gson gson = new Gson();

    public DashboardMetricasModel buscarMetricas() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/metricas")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Falha ao buscar métricas do dashboard: " + response.message());
            }

            return gson.fromJson(response.body().string(), DashboardMetricasModel.class);
        }
    }


    public long buscarContagemEstoqueCritico() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/estoque-critico")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Falha ao buscar contagem de estoque crítico: " + response.message());
            }

            String responseBody = response.body().string();
            return Long.parseLong(responseBody);
        }
    }
}