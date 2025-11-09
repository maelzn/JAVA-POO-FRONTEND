package br.com.app.model;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;

public class DashboardMetricasModel {

    @SerializedName("totalVendidoDia")
    private BigDecimal totalVendidoDia;

    @SerializedName("clientesAtendidosDia")
    private long clientesAtendidosDia;

    // Getters
    public BigDecimal getTotalVendidoDia() { return totalVendidoDia; }

    public long getClientesAtendidosDia() { return clientesAtendidosDia; }
}