package br.edu.fateczl.tcc.specification;

import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.enums.traje.TamanhoTraje;
import br.edu.fateczl.tcc.enums.traje.TipoTraje;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class TrajeSpecification {

    private static final String STATUS = "status";
    private static final String GENERO = "genero";
    private static final String TIPO = "tipo";
    private static final String TAMANHO = "tamanho";
    private static final String NOME = "nome";
    private static final String DESCRICAO = "descricao";
    private static final String COR = "cor";

    private TrajeSpecification () { }

    public static Specification<Traje> comStatus(StatusTraje status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get(STATUS), status);
    }

    public static Specification<Traje> comGenero(SexoEnum genero) {
        return (root, query, cb) ->
                genero == null ? null : cb.equal(root.get(GENERO), genero);
    }

    public static Specification<Traje> comTipo(TipoTraje tipo) {
        return (root, query, cb) ->
                tipo == null ? null : cb.equal(root.get(TIPO), tipo);
    }

    public static Specification<Traje> comTamanho(TamanhoTraje tamanho) {
        return (root, query, cb) ->
                tamanho == null ? null : cb.equal(root.get(TAMANHO), tamanho);
    }

    public static Specification<Traje> comBusca(String busca) {
        return (root, query, cb) -> {
            if (busca == null || busca.isEmpty()) {
                return null;
            }

            String termo = "%" + busca.toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get(NOME)), termo),
                    cb.like(cb.lower(root.get(DESCRICAO)), termo),
                    cb.like(cb.lower(root.get(COR)), termo));
        };
    }

    public static Specification<Traje> comFiltros(
            StatusTraje status,
            SexoEnum genero,
            TipoTraje tipo,
            TamanhoTraje tamanho,
            String busca) {
        return Specification.where(comStatus(status))
                .and(comGenero(genero))
                .and(comTipo(tipo))
                .and(comTamanho(tamanho))
                .and(comBusca(busca));
    }
}