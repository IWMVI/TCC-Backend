package br.edu.fateczl.tcc.dto.traje;

import br.edu.fateczl.tcc.enums.traje.CondicaoTraje;
import br.edu.fateczl.tcc.enums.traje.CorTraje;
import br.edu.fateczl.tcc.enums.traje.EstampaTraje;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.enums.traje.TamanhoTraje;
import br.edu.fateczl.tcc.enums.traje.TecidoTraje;
import br.edu.fateczl.tcc.enums.traje.TexturaTraje;
import br.edu.fateczl.tcc.enums.traje.TipoTraje;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TrajeResponse(

                Long id,
                String descricao,
                TamanhoTraje tamanho,
                CorTraje cor,
                TipoTraje tipo,
                SexoEnum genero,
                BigDecimal valorItem,
                StatusTraje status,
                String nome,
                TecidoTraje tecido,
                EstampaTraje estampa,
                TexturaTraje textura,
                CondicaoTraje condicao,
                String imagemUrl,
                LocalDateTime dataCadastro

) {
}
