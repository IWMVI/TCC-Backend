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
@Table(name = "medida_feminina")
@Entity(name = "medida_feminina")
@Inheritance(strategy = InheritanceType.JOINED)
public class MedidaFeminina extends Medida {

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal alturaBusto;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal raioBusto;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal corpo;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal ombro;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal decote;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal quadril;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal comprimentoVestido;

    public void atualizar(BigDecimal cintura, BigDecimal manga, SexoEnum sexo, LocalDate dataMedida, Cliente cliente, BigDecimal alturaBusto, BigDecimal raioBusto, BigDecimal corpo, BigDecimal ombro, BigDecimal decote, BigDecimal quadril, BigDecimal comprimentoVestido) {
        super.atualizar(cintura, manga, sexo, dataMedida, cliente);
        this.alturaBusto = alturaBusto;
        this.raioBusto = raioBusto;
        this.corpo = corpo;
        this.ombro = ombro;
        this.decote = decote;
        this.quadril = quadril;
        this.comprimentoVestido = comprimentoVestido;
    }
}