package br.com.venda.service;

import br.com.common.exception.ApiServiceException;
import br.com.common.http.ApiClient;
import br.com.common.service.LocalDateAdapter;
import br.com.venda.enums.FormaPagamento;
import br.com.common.service.LocalDateTimeAdapter;
import br.com.venda.model.VendaRequest;
import br.com.venda.model.VendaModel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.GsonBuilder;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class VendaService {

    private static final String BASE_URL = "http://localhost:8080/api/vendas";
    private final OkHttpClient client = ApiClient.getClient();
    private final Gson gson;

    public VendaService() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    public List<VendaModel> buscarVendasPorPeriodo(LocalDateTime dataInicio, LocalDateTime dataFim) throws IOException, ApiServiceException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(BASE_URL).newBuilder();
        urlBuilder.addQueryParameter("dataInicio", dataInicio.toString());
        urlBuilder.addQueryParameter("dataFim", dataFim.toString());

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (!response.isSuccessful()) {
                String errorMessage = responseBody != null ? responseBody : "O servidor não retornou detalhes do erro.";
                throw new ApiServiceException("Erro ao buscar relatório de vendas: " + errorMessage, response.code());
            }

            Type listType = new TypeToken<List<VendaModel>>() {}.getType();
            return gson.fromJson(responseBody, listType);
        }
    }

    public List<VendaModel> buscarVendasPendentes() throws IOException, ApiServiceException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/pendentes")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (!response.isSuccessful()) {
                throw new ApiServiceException("Erro ao buscar vendas pendentes: " + responseBody, response.code());
            }

            if (responseBody == null) return Collections.emptyList();

            Type listType = new TypeToken<List<VendaModel>>() {}.getType();
            return gson.fromJson(responseBody, listType);
        }
    }

    public void finalizarVendaPendente(Long vendaId, FormaPagamento formaPagamento) throws IOException, ApiServiceException {
        String json = String.format("{\"formaPagamento\": \"%s\"}", formaPagamento.name());
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(BASE_URL + "/" + vendaId + "/finalizar")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMessage = response.body() != null ? response.body().string() : "O servidor não retornou detalhes do erro.";
                throw new ApiServiceException("Erro ao finalizar venda: " + errorMessage, response.code());
            }
        }
    }

    public void registrarVenda(VendaRequest vendaRequest) throws IOException, ApiServiceException {
        String json = gson.toJson(vendaRequest);
        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-utf-8"));

        Request request = new Request.Builder()
                .url(BASE_URL)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMessage = response.body() != null ? response.body().string() : "O servidor não retornou detalhes do erro.";
                throw new ApiServiceException(errorMessage, response.code());
            }
            // Para um POST bem-sucedido, não precisamos necessariamente processar a resposta aqui.
        }
    }
}