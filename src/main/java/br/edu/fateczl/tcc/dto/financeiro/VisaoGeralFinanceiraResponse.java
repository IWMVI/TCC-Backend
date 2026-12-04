package br.edu.fateczl.tcc.dto.financeiro;

import java.math.BigDecimal;

public record VisaoGeralFinanceiraResponse(
        BigDecimal receitaNoMes,
        BigDecimal despesasNoMes,
        BigDecimal saldoLiquido,
        BigDecimal aReceberEmAtraso
) {
}