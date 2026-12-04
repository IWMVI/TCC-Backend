package br.edu.fateczl.tcc.repository;

import br.edu.fateczl.tcc.domain.financeiro.Financeiro;
import br.edu.fateczl.tcc.domain.financeiro.TipoContaFinanceira;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FinanceiroRepository extends JpaRepository<Financeiro, Long> {

    List<Financeiro> findAllByTipoOrderByDataVencimentoAsc(TipoContaFinanceira tipo);

    Optional<Financeiro> findByIdAndTipo(Long id, TipoContaFinanceira tipo);

    List<Financeiro> findAllByTipoAndDataLiquidacaoBetweenOrderByDataLiquidacaoAsc(
            TipoContaFinanceira tipo, LocalDate inicio, LocalDate fim);

    List<Financeiro> findAllByTipoAndDataLiquidacaoIsNullAndDataVencimentoBeforeOrderByDataVencimentoAsc(
            TipoContaFinanceira tipo, LocalDate data);

    @Query("select coalesce(sum(c.valor), 0) from Financeiro c " +
            "where c.tipo = :tipo and c.dataLiquidacao between :inicio and :fim")
    BigDecimal somarLiquidadasNoPeriodo(
            @Param("tipo") TipoContaFinanceira tipo,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("select coalesce(sum(c.valor), 0) from Financeiro c " +
            "where c.tipo = :tipo and c.dataLiquidacao is null and c.dataVencimento < :data")
    BigDecimal somarVencidasNaoLiquidadas(
            @Param("tipo") TipoContaFinanceira tipo,
            @Param("data") LocalDate data);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Financeiro c where c.id = :id and c.tipo = :tipo")
    Optional<Financeiro> findByIdAndTipoForUpdate(
            @Param("id") Long id,
            @Param("tipo") TipoContaFinanceira tipo);
}