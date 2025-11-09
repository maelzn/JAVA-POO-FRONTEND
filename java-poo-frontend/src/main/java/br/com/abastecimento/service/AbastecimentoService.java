package br.com.abastecimento.service;

import br.com.abastecimento.model.BombaModel;
import br.com.common.http.ApiClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;
import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public class AbastecimentoService {

    private static final String BASE_URL = "http://localhost:8080/api/abastecimentos";
    private final OkHttpClient client = ApiClient.getClient();
    private final Gson gson = new Gson();
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /**
     * Busca o status atual de todas as bombas do backend.
     *
     * @return Uma lista de BombaModel com os dados em tempo real.
     * @throws IOException Se ocorrer um erro de comunicação com a API.
     */
    public List<BombaModel> buscarStatusBombas() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                System.err.println("Erro ao buscar status das bombas: " + response);
                // Lança uma exceção para que a View possa tratar o erro
                throw new IOException("Falha ao buscar dados das bombas: " + response.message());
            }

            // O backend envia uma lista direta, então usamos um TypeToken para desserializar
            Type listType = new TypeToken<List<BombaModel>>() {}.getType();
            return gson.fromJson(response.body().string(), listType);
        } catch (Exception e) {
            // Loga o erro e relança como IOException para ser tratado na camada da View
            System.err.println("Exceção no serviço de abastecimento: " + e.getMessage());
            throw new IOException("Não foi possível conectar ao servidor para buscar o status das bombas.", e);
        }
    }

    public void iniciarAbastecimento(long bombaId, String placa, long produtoId, long frentistaId) throws IOException {
        String json = String.format(
                "{\"placaVeiculo\": \"%s\", \"produtoId\": %d, \"frentistaId\": %d}",
                placa, produtoId, frentistaId
        );

        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/" + bombaId + "/iniciar")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Falha ao iniciar abastecimento: " + response.body().string());
            }
        }
    }

    public void finalizarAbastecimento(long bombaId, BigDecimal litros, BigDecimal valor) throws IOException {
        String json = String.format(
                "{\"litros\": %s, \"valor\": %s}",
                litros.toPlainString(), valor.toPlainString()
        );

        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/" + bombaId + "/finalizar")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Falha ao finalizar abastecimento: " + response.body().string());
            }
        }
    }

    public void pausarAbastecimento(long bombaId) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/" + bombaId + "/pausar")
                .put(RequestBody.create(new byte[0])) // PUT sem corpo
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Falha ao pausar abastecimento: " + response.body().string());
            }
        }
    }

    public void retomarAbastecimento(long bombaId) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/" + bombaId + "/retomar")
                .put(RequestBody.create(new byte[0])) // PUT sem corpo
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Falha ao retomar abastecimento: " + response.body().string());
            }
        }
    }

    public void atualizarValores(long bombaId, BigDecimal litros, BigDecimal valor) throws IOException {
        String json = String.format(
                "{\"litros\": %s, \"valor\": %s}",
                litros.toPlainString(), valor.toPlainString()
        );

        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/" + bombaId + "/atualizar-valores")
                .put(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Falha ao atualizar valores do abastecimento: " + response.body().string());
            }
        }
    }
}