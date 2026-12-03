package br.edu.fateczl.tcc.domain.devolucao;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@ToString
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "devolucao")
@Entity(name = "devolucao")
public class Devolucao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dataDevolucao;

    @Column(length = 200)
    private String observacoes;

    @Column(precision = 8, scale = 2)
    private BigDecimal valorMulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluguel", nullable = false)
    private Aluguel aluguel;

    public void atualizar(LocalDate dataDevolucao, String observacoes, BigDecimal valorMulta) {
        this.dataDevolucao = dataDevolucao;
        this.observacoes = observacoes;
        this.valorMulta = valorMulta;
    }
}