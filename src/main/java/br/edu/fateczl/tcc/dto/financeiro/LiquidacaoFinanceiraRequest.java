package br.edu.fateczl.tcc.dto.financeiro;

import java.time.LocalDate;

public record LiquidacaoFinanceiraRequest(LocalDate dataLiquidacao) {
}