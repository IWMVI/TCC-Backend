package br.edu.fateczl.tcc.mapper;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.devolucao.Devolucao;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoResponse;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoUpdateRequest;

public class DevolucaoMapper {

    private DevolucaoMapper() {}

    public static Devolucao toEntity(DevolucaoRequest dto, Aluguel aluguel) {
        return Devolucao.builder()
                .dataDevolucao(dto.dataDevolucao())
                .observacoes(dto.observacoes())
                .valorMulta(dto.valorMulta())
                .aluguel(aluguel)
                .build();
    }

    public static void updateEntity(Devolucao entity, DevolucaoUpdateRequest dto) {
        entity.atualizar(
                dto.dataDevolucao(),
                dto.observacoes(),
                dto.valorMulta()
        );
    }

    public static DevolucaoResponse toResponse(Devolucao entity) {
        return new DevolucaoResponse(
                entity.getId(),
                entity.getDataDevolucao(),
                entity.getObservacoes(),
                entity.getValorMulta(),
                entity.getAluguel().getId()
        );
    }
}