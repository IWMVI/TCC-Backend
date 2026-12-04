package br.edu.fateczl.tcc.dto.financeiro;

import java.math.BigDecimal;

public record FluxoCaixaMesResponse(
        int ano,
        int mes,
        BigDecimal entradas,
        BigDecimal saidas,
        BigDecimal saldoLiquido
) {
}