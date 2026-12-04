package br.edu.fateczl.tcc.domain.aluguel;

import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.enums.aluguel.TipoOcasiao;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "aluguel", indexes = {
        @Index(name = "idx_aluguel_status", columnList = "status"),
        @Index(name = "idx_aluguel_status_data_devolucao", columnList = "status, data_devolucao")
})
@Entity(name = "aluguel")
public class Aluguel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dataAluguel;

    @Column(nullable = false)
    private LocalDate dataRetirada;

    @Column(nullable = false)
    private LocalDate dataDevolucao;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal valorTotal;

    @Column(precision = 8, scale = 2)
    private BigDecimal valorDesconto;

    @Column(precision = 8, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal valorMulta = BigDecimal.ZERO;

    @Column(length = 200)
    private String observacoes;

    @Column(length = 9, nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusAluguel status;

    @Column(length = 18)
    @Enumerated(EnumType.STRING)
    private TipoOcasiao ocasiao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "aluguel", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ItemAluguel> itens = new ArrayList<>();

    public Aluguel(Long id, LocalDate dataAluguel, LocalDate dataRetirada, LocalDate dataDevolucao,
                   BigDecimal valorTotal, BigDecimal valorDesconto, String observacoes,
                   StatusAluguel status, TipoOcasiao ocasiao, Cliente cliente) {
        this.id = id;
        this.dataAluguel = dataAluguel;
        this.dataRetirada = dataRetirada;
        this.dataDevolucao = dataDevolucao;
        this.valorTotal = valorTotal;
        this.valorDesconto = valorDesconto;
        this.valorMulta = BigDecimal.ZERO;
        this.observacoes = observacoes;
        this.status = status;
        this.ocasiao = ocasiao;
        this.cliente = cliente;
        this.itens = new ArrayList<>();
    }
}