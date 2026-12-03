package br.edu.fateczl.tcc.domain.aluguel;

import br.edu.fateczl.tcc.domain.traje.Traje;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@ToString
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "item_aluguel")
@Entity(name = "item_aluguel")
public class ItemAluguel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluguel", nullable = false)
    private Aluguel aluguel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_traje", nullable = false)
    private Traje traje;

    public void atualizar(Aluguel aluguel, Traje traje) {
        this.aluguel = aluguel;
        this.traje = traje;
    }
}