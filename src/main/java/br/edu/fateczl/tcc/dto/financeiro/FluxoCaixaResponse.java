package br.edu.fateczl.tcc.dto.financeiro;

import java.util.List;

public record FluxoCaixaResponse(List<FluxoCaixaMesResponse> meses) {
}