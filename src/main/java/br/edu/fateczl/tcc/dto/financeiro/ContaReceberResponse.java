package br.edu.fateczl.tcc.dto.financeiro;

import br.edu.fateczl.tcc.domain.financeiro.StatusContaFinanceira;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaReceberResponse(
        Long id,
        Long clienteId,
        String cliente,
        Long aluguelId,
        String referencia,
        String descricao,
        BigDecimal valor,
        LocalDate dataVencimento,
        LocalDate dataLiquidacao,
        StatusContaFinanceira status
) {
}