package br.edu.fateczl.tcc.domain.traje;

import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import br.edu.fateczl.tcc.enums.traje.CondicaoTraje;
import br.edu.fateczl.tcc.enums.traje.CorTraje;
import br.edu.fateczl.tcc.enums.traje.EstampaTraje;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.enums.traje.TamanhoTraje;
import br.edu.fateczl.tcc.enums.traje.TecidoTraje;
import br.edu.fateczl.tcc.enums.traje.TexturaTraje;
import br.edu.fateczl.tcc.enums.traje.TipoTraje;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "traje", indexes = {
        @Index(name = "idx_traje_status", columnList = "status")
})
@Entity(name = "traje")
public class Traje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 200, nullable = false)
    private String descricao;

    @Column(length = 2, nullable = false)
    @Enumerated(EnumType.STRING)
    private TamanhoTraje tamanho;

    @Column(length = 8, nullable = false)
    @Enumerated(EnumType.STRING)
    private CorTraje cor;

    @Column(length = 8, nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoTraje tipo;

    @Column(length = 9, nullable = false)
    @Enumerated(EnumType.STRING)
    private SexoEnum genero;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal valorItem;

    @Column(length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusTraje status;

    @Column(length = 50, nullable = false)
    private String nome;

    @Column(length = 10, nullable = false)
    @Enumerated(EnumType.STRING)
    private TecidoTraje tecido;

    @Column(length = 17, nullable = false)
    @Enumerated(EnumType.STRING)
    private EstampaTraje estampa;

    @Column(length = 9, nullable = false)
    @Enumerated(EnumType.STRING)
    private TexturaTraje textura;

    @Column(length = 13, nullable = false)
    @Enumerated(EnumType.STRING)
    private CondicaoTraje condicao;

    @Column(columnDefinition = "LONGTEXT")
    private String imagemUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @PrePersist
    protected void onCreate() {
        this.dataCadastro = LocalDateTime.now();
    }

    public void atualizar(String descricao, TamanhoTraje tamanho, CorTraje cor, TipoTraje tipo, SexoEnum genero,
                          BigDecimal valorItem, StatusTraje status, String nome, TecidoTraje tecido, EstampaTraje estampa,
                          TexturaTraje textura, CondicaoTraje condicao, String imagemUrl) {
        this.descricao = descricao;
        this.tamanho = tamanho;
        this.cor = cor;
        this.tipo = tipo;
        this.imagemUrl = imagemUrl;
        this.genero = genero;
        this.valorItem = valorItem;
        this.status = status;
        this.nome = nome;
        this.tecido = tecido;
        this.estampa = estampa;
        this.textura = textura;
        this.condicao = condicao;
    }
}