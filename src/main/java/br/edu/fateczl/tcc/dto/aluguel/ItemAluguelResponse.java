package br.edu.fateczl.tcc.dto.aluguel;

import br.edu.fateczl.tcc.enums.traje.CorTraje;
import br.edu.fateczl.tcc.enums.traje.TamanhoTraje;
import br.edu.fateczl.tcc.enums.traje.TipoTraje;

import java.math.BigDecimal;

public record ItemAluguelResponse(

        Long trajeId,
        String nomeTraje,
        TipoTraje tipo,
        TamanhoTraje tamanho,
        CorTraje cor,
        BigDecimal valorItem

) { }
