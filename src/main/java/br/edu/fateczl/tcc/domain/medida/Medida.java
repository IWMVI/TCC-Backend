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
@EqualsAndHashCode
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medida")
@Entity(name = "medida")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Medida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal cintura;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal manga;

    @Column(length = 9, nullable = false)
    @Enumerated(EnumType.STRING)
    private SexoEnum sexo;

    @Column(nullable = false)
    private LocalDate dataMedida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    public void atualizar(BigDecimal cintura, BigDecimal manga, SexoEnum sexo, LocalDate dataMedida, Cliente cliente) {
        this.cintura = cintura;
        this.manga = manga;
        this.sexo = sexo;
        this.dataMedida = dataMedida;
        this.cliente = cliente;
    }
}