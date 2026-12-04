package br.edu.fateczl.tcc.service.financeiro;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.domain.financeiro.Financeiro;
import br.edu.fateczl.tcc.domain.financeiro.TipoContaFinanceira;
import br.edu.fateczl.tcc.dto.financeiro.ContaPagarRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberRequest;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.ClienteRepository;
import br.edu.fateczl.tcc.repository.FinanceiroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = {FinanceiroServiceCacheTest.TestConfig.class, FinanceiroService.class})
class FinanceiroServiceCacheTest {

    @Configuration
    @EnableCaching
    static class TestConfig {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(
                    CacheNames.FINANCEIRO_VISAO_GERAL, CacheNames.FINANCEIRO_FLUXO_CAIXA);
        }

        @Bean
        FinanceiroRepository financeiroRepository() {
            return mock(FinanceiroRepository.class);
        }

        @Bean
        ClienteRepository clienteRepository() {
            return mock(ClienteRepository.class);
        }

        @Bean
        AluguelRepository aluguelRepository() {
            return mock(AluguelRepository.class);
        }

        @Bean
        Clock clock() {
            return Clock.fixed(LocalDate.of(2026, 3, 15).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        }
    }

    @Autowired
    private FinanceiroService financeiroService;
    @Autowired
    private FinanceiroRepository financeiroRepository;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private CacheManager cacheManager;

    @Test
    void segundaChamadaDeVisaoGeralNaoConsultaRepositorio() {
        when(financeiroRepository.somarLiquidadasNoPeriodo(any(), any(), any())).thenReturn(BigDecimal.TEN);
        when(financeiroRepository.somarVencidasNaoLiquidadas(any(), any())).thenReturn(BigDecimal.ONE);

        financeiroService.buscarVisaoGeral();
        financeiroService.buscarVisaoGeral();

        verify(financeiroRepository, times(1)).somarVencidasNaoLiquidadas(any(), any());
    }

    @Test
    void segundaChamadaDeFluxoCaixaComMesmoIntervaloNaoConsultaRepositorio() {
        when(financeiroRepository.findAllByTipoAndDataLiquidacaoBetweenOrderByDataLiquidacaoAsc(any(), any(), any()))
                .thenReturn(List.of());

        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 3, 1);
        financeiroService.buscarFluxoCaixa(inicio, fim);
        financeiroService.buscarFluxoCaixa(inicio, fim);

        verify(financeiroRepository, times(2))
                .findAllByTipoAndDataLiquidacaoBetweenOrderByDataLiquidacaoAsc(any(), any(), any());
    }

    static List<Consumer<FinanceiroService>> escritasFinanceiras() {
        ContaPagarRequest pagarRequest = mock(ContaPagarRequest.class);
        when(pagarRequest.fornecedor()).thenReturn("Fornecedor");
        when(pagarRequest.descricao()).thenReturn("Despesa");
        when(pagarRequest.valor()).thenReturn(BigDecimal.TEN);
        when(pagarRequest.dataVencimento()).thenReturn(LocalDate.of(2026, 4, 1));

        ContaReceberRequest receberRequest = mock(ContaReceberRequest.class);
        when(receberRequest.clienteId()).thenReturn(1L);
        when(receberRequest.aluguelId()).thenReturn(null);
        when(receberRequest.descricao()).thenReturn("Receita");
        when(receberRequest.valor()).thenReturn(BigDecimal.TEN);
        when(receberRequest.dataVencimento()).thenReturn(LocalDate.of(2026, 4, 1));

        return List.of(
                service -> service.criarContaPagar(pagarRequest),
                service -> service.atualizarContaPagar(1L, pagarRequest),
                service -> service.deletarContaPagar(1L),
                service -> service.liquidarContaPagar(1L, null),
                service -> service.criarContaReceber(receberRequest),
                service -> service.atualizarContaReceber(1L, receberRequest),
                service -> service.deletarContaReceber(1L),
                service -> service.liquidarContaReceber(1L, null)
        );
    }

    @ParameterizedTest
    @MethodSource("escritasFinanceiras")
    void cadaEscritaEvictaOsDoisCachesFinanceiros(Consumer<FinanceiroService> escrita) {
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 2, 1);
        LocalDate outroInicio = LocalDate.of(2026, 2, 1);
        LocalDate outroFim = LocalDate.of(2026, 3, 1);
        cacheManager.getCache(CacheNames.FINANCEIRO_VISAO_GERAL).put(SimpleKey.EMPTY, "valor-velho");
        cacheManager.getCache(CacheNames.FINANCEIRO_FLUXO_CAIXA).put(new SimpleKey(inicio, fim), "intervalo-1");
        cacheManager.getCache(CacheNames.FINANCEIRO_FLUXO_CAIXA).put(
                new SimpleKey(outroInicio, outroFim), "intervalo-2");

        Financeiro conta = mock(Financeiro.class);
        Cliente cliente = mock(Cliente.class);
        lenient().when(conta.getTipo()).thenReturn(TipoContaFinanceira.PAGAR);
        lenient().when(conta.getDataLiquidacao()).thenReturn(null);
        lenient().when(conta.getDataVencimento()).thenReturn(LocalDate.of(2026, 4, 1));
        lenient().when(conta.getCliente()).thenReturn(cliente);
        lenient().when(conta.getAluguel()).thenReturn(null);
        lenient().when(cliente.getId()).thenReturn(1L);
        lenient().when(cliente.getNome()).thenReturn("Cliente");
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        lenient().when(financeiroRepository.findByIdAndTipo(any(), any())).thenReturn(Optional.of(conta));
        lenient().when(financeiroRepository.findByIdAndTipoForUpdate(any(), any())).thenReturn(Optional.of(conta));
        lenient().when(financeiroRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        escrita.accept(financeiroService);

        assertNull(cacheManager.getCache(CacheNames.FINANCEIRO_VISAO_GERAL).get(SimpleKey.EMPTY));
        assertNull(cacheManager.getCache(CacheNames.FINANCEIRO_FLUXO_CAIXA).get(new SimpleKey(inicio, fim)));
        assertNull(cacheManager.getCache(CacheNames.FINANCEIRO_FLUXO_CAIXA).get(new SimpleKey(outroInicio, outroFim)));
    }
}