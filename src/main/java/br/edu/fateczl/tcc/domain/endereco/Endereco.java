package br.edu.fateczl.tcc.domain.endereco;

import br.edu.fateczl.tcc.enums.endereco.SiglaEstados;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@ToString
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Endereco {

    private String cep;
    private String logradouro;
    private String numero;
    private String cidade;
    private String bairro;
    private SiglaEstados estado;
    private String complemento;

}