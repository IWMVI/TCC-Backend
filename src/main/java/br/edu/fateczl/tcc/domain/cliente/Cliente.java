package br.edu.fateczl.tcc.domain.cliente;

import br.edu.fateczl.tcc.domain.medida.Medida;
import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.endereco.Endereco;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Entity
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false)
    private String nome;

    @Column(length = 14, nullable = false, unique = true)
    private String cpfCnpj;

    @Column(length = 50, nullable = false, unique = true)
    private String email;

    @Column(length = 11, nullable = false)
    private String celular;

    @Column(length = 9)
    @Enumerated(EnumType.STRING)
    private SexoEnum sexo;

    @Embedded
    private Endereco endereco;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDate dataCadastro;

    @Column(nullable = false)
    private Boolean ativo = true;

    @JsonIgnore
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Medida> medidas;

    @JsonIgnore
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Aluguel> alugueis;

    public void atualizar(String nome, String cpfCnpj, String email, String celular, SexoEnum sexo, Endereco endereco) {
        this.nome = nome;
        this.cpfCnpj = cpfCnpj;
        this.email = email;
        this.celular = celular;
        this.sexo = sexo;
        this.endereco = endereco;
    }

}