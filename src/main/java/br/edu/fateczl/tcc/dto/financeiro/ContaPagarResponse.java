package br.edu.fateczl.tcc.dto.financeiro;

import br.edu.fateczl.tcc.domain.financeiro.StatusContaFinanceira;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaPagarResponse(
        Long id,
        String fornecedor,
        String descricao,
        BigDecimal valor,
        LocalDate dataVencimento,
        LocalDate dataLiquidacao,
        StatusContaFinanceira status
) {
}