package br.edu.fateczl.tcc.domain.medida;

import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@ToString
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medida_masculina")
@Entity(name = "medida_masculina")
@Inheritance(strategy = InheritanceType.JOINED)
public class MedidaMasculina extends Medida {

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal colarinho;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal barra;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal torax;

    public void atualizar(BigDecimal cintura, BigDecimal manga, SexoEnum sexo, LocalDate dataMedida, Cliente cliente, BigDecimal colarinho, BigDecimal barra, BigDecimal torax) {
        super.atualizar(cintura, manga, sexo, dataMedida, cliente);
        this.colarinho = colarinho;
        this.barra = barra;
        this.torax = torax;
    }

}