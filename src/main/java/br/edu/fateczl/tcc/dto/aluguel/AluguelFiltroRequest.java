package br.edu.fateczl.tcc.dto.aluguel;

import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.enums.aluguel.TipoOcasiao;

import java.time.LocalDate;

public record AluguelFiltroRequest(

        StatusAluguel status,
        String nomeCliente,
        LocalDate dataRetiradaInicio,
        LocalDate dataRetiradaFim,
        TipoOcasiao ocasiao

) { }
