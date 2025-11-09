package br.com.abastecimento.model;

import br.com.abastecimento.enums.StatusBomba;

import java.math.BigDecimal;

/**
 * Modelo de dados para representar uma bomba de combustível no painel.
 */
public record BombaModel(
        long id,
        String pumpNumber,
        String track,
        StatusBomba status,
        String vehiclePlate,
        String fuelType,
        Long produtoId,
        BigDecimal liters,
        BigDecimal value,
        Integer durationMinutes,
        Long frentistaId,
        String nomeFrentista
) {}