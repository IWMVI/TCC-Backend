package br.edu.fateczl.tcc.service.financeiro;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.domain.financeiro.Financeiro;
import br.edu.fateczl.tcc.domain.financeiro.StatusContaFinanceira;
import br.edu.fateczl.tcc.domain.financeiro.TipoContaFinanceira;
import br.edu.fateczl.tcc.dto.financeiro.ContaPagarRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaPagarResponse;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberResponse;
import br.edu.fateczl.tcc.dto.financeiro.FluxoCaixaMesResponse;
import br.edu.fateczl.tcc.dto.financeiro.FluxoCaixaResponse;
import br.edu.fateczl.tcc.dto.financeiro.VisaoGeralFinanceiraResponse;
import br.edu.fateczl.tcc.exception.BusinessException;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.ClienteRepository;
import br.edu.fateczl.tcc.repository.FinanceiroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FinanceiroService {

    private static final String RESOURCE_CONTA_PAGAR = "Conta a pagar";
    private static final String RESOURCE_CONTA_RECEBER = "Conta a receber";
    private static final String RESOURCE_CLIENTE = "Cliente";
    private static final String RESOURCE_ALUGUEL = "Aluguel";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    private final FinanceiroRepository contaRepository;
    private final ClienteRepository clienteRepository;
    private final AluguelRepository aluguelRepository;
    private final Clock clock;

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaPagarResponse criarContaPagar(ContaPagarRequest request) {
        Financeiro conta = new Financeiro();
        conta.setTipo(TipoContaFinanceira.PAGAR);
        aplicarDadosPagar(conta, request);
        return paraContaPagar(contaRepository.save(conta));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaPagarResponse atualizarContaPagar(Long id, ContaPagarRequest request) {
        Financeiro conta = buscarConta(id, TipoContaFinanceira.PAGAR);
        validarNaoLiquidada(conta);
        aplicarDadosPagar(conta, request);
        return paraContaPagar(contaRepository.save(conta));
    }

    @Transactional(readOnly = true)
    public ContaPagarResponse buscarContaPagar(Long id) {
        return paraContaPagar(buscarConta(id, TipoContaFinanceira.PAGAR));
    }

    @Transactional(readOnly = true)
    public List<ContaPagarResponse> listarContasPagar() {
        return contaRepository.findAllByTipoOrderByDataVencimentoAsc(TipoContaFinanceira.PAGAR)
                .stream()
                .map(this::paraContaPagar)
                .toList();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public void deletarContaPagar(Long id) {
        Financeiro conta = buscarConta(id, TipoContaFinanceira.PAGAR);
        validarNaoLiquidada(conta);
        contaRepository.delete(conta);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaPagarResponse liquidarContaPagar(Long id, LocalDate dataLiquidacao) {
        Financeiro conta = buscarContaParaLiquidacao(id, TipoContaFinanceira.PAGAR);
        liquidar(conta, dataLiquidacao);
        return paraContaPagar(conta);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaReceberResponse criarContaReceber(ContaReceberRequest request) {
        Financeiro conta = new Financeiro();
        conta.setTipo(TipoContaFinanceira.RECEBER);
        aplicarDadosReceber(conta, request);
        return paraContaReceber(contaRepository.save(conta));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaReceberResponse atualizarContaReceber(Long id, ContaReceberRequest request) {
        Financeiro conta = buscarConta(id, TipoContaFinanceira.RECEBER);
        validarNaoLiquidada(conta);
        aplicarDadosReceber(conta, request);
        return paraContaReceber(contaRepository.save(conta));
    }

    @Transactional(readOnly = true)
    public ContaReceberResponse buscarContaReceber(Long id) {
        return paraContaReceber(buscarConta(id, TipoContaFinanceira.RECEBER));
    }

    @Transactional(readOnly = true)
    public List<ContaReceberResponse> listarContasReceber() {
        return contaRepository.findAllByTipoOrderByDataVencimentoAsc(TipoContaFinanceira.RECEBER)
                .stream()
                .map(this::paraContaReceber)
                .toList();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public void deletarContaReceber(Long id) {
        Financeiro conta = buscarConta(id, TipoContaFinanceira.RECEBER);
        validarNaoLiquidada(conta);
        contaRepository.delete(conta);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL, allEntries = true),
            @CacheEvict(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA, allEntries = true)
    })
    public ContaReceberResponse liquidarContaReceber(Long id, LocalDate dataLiquidacao) {
        Financeiro conta = buscarContaParaLiquidacao(id, TipoContaFinanceira.RECEBER);
        liquidar(conta, dataLiquidacao);
        return paraContaReceber(conta);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.FINANCEIRO_VISAO_GERAL)
    public VisaoGeralFinanceiraResponse buscarVisaoGeral() {
        LocalDate hoje = LocalDate.now(clock);
        LocalDate inicioMes = hoje.withDayOfMonth(1);
        LocalDate fimMes = hoje.withDayOfMonth(hoje.lengthOfMonth());
        BigDecimal receita = somar(TipoContaFinanceira.RECEBER, inicioMes, fimMes);
        BigDecimal despesas = somar(TipoContaFinanceira.PAGAR, inicioMes, fimMes);
        BigDecimal emAtraso = contaRepository.somarVencidasNaoLiquidadas(TipoContaFinanceira.RECEBER, hoje);

        return new VisaoGeralFinanceiraResponse(receita, despesas, receita.subtract(despesas), emAtraso);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.FINANCEIRO_FLUXO_CAIXA)
    public FluxoCaixaResponse buscarFluxoCaixa(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new BusinessException("As datas inicial e final são obrigatórias");
        }
        if (inicio.isAfter(fim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final");
        }

        Map<YearMonth, BigDecimal> entradas = agruparPorMes(
                contaRepository.findAllByTipoAndDataLiquidacaoBetweenOrderByDataLiquidacaoAsc(
                        TipoContaFinanceira.RECEBER, inicio, fim));
        Map<YearMonth, BigDecimal> saidas = agruparPorMes(
                contaRepository.findAllByTipoAndDataLiquidacaoBetweenOrderByDataLiquidacaoAsc(
                        TipoContaFinanceira.PAGAR, inicio, fim));

        List<FluxoCaixaMesResponse> meses = new ArrayList<>();
        YearMonth mesAtual = YearMonth.from(inicio);
        YearMonth mesFinal = YearMonth.from(fim);
        while (!mesAtual.isAfter(mesFinal)) {
            BigDecimal valorEntradas = entradas.getOrDefault(mesAtual, ZERO);
            BigDecimal valorSaidas = saidas.getOrDefault(mesAtual, ZERO);
            meses.add(new FluxoCaixaMesResponse(
                    mesAtual.getYear(),
                    mesAtual.getMonthValue(),
                    valorEntradas,
                    valorSaidas,
                    valorEntradas.subtract(valorSaidas)));
            mesAtual = mesAtual.plusMonths(1);
        }

        return new FluxoCaixaResponse(meses);
    }

    private void aplicarDadosPagar(Financeiro conta, ContaPagarRequest request) {
        conta.setFornecedor(request.fornecedor().trim());
        conta.setDescricao(request.descricao().trim());
        conta.setValor(request.valor());
        conta.setDataVencimento(request.dataVencimento());
        conta.setCliente(null);
        conta.setAluguel(null);
    }

    private void aplicarDadosReceber(Financeiro conta, ContaReceberRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_CLIENTE, request.clienteId()));
        Aluguel aluguel = null;
        if (request.aluguelId() != null) {
            aluguel = aluguelRepository.findByIdWithCliente(request.aluguelId())
                    .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_ALUGUEL, request.aluguelId()));
            if (!aluguel.getCliente().getId().equals(cliente.getId())) {
                throw new BusinessException("O aluguel informado não pertence ao cliente selecionado");
            }
        }

        conta.setCliente(cliente);
        conta.setAluguel(aluguel);
        conta.setDescricao(request.descricao().trim());
        conta.setValor(request.valor());
        conta.setDataVencimento(request.dataVencimento());
        conta.setFornecedor(null);
    }

    private void liquidar(Financeiro conta, LocalDate dataLiquidacao) {
        validarNaoLiquidada(conta);
        LocalDate dataEfetiva = dataLiquidacao == null ? LocalDate.now(clock) : dataLiquidacao;
        if (dataEfetiva.isAfter(LocalDate.now(clock))) {
            throw new BusinessException("A data de liquidação não pode ser futura");
        }
        conta.setDataLiquidacao(dataEfetiva);
        contaRepository.save(conta);
    }

    private Financeiro buscarContaParaLiquidacao(Long id, TipoContaFinanceira tipo) {
        return contaRepository.findByIdAndTipoForUpdate(id, tipo)
                .orElseThrow(() -> new ResourceNotFoundException(nomeRecurso(tipo), id));
    }

    private Financeiro buscarConta(Long id, TipoContaFinanceira tipo) {
        return contaRepository.findByIdAndTipo(id, tipo)
                .orElseThrow(() -> new ResourceNotFoundException(nomeRecurso(tipo), id));
    }

    private String nomeRecurso(TipoContaFinanceira tipo) {
        return tipo == TipoContaFinanceira.PAGAR ? RESOURCE_CONTA_PAGAR : RESOURCE_CONTA_RECEBER;
    }

    private void validarNaoLiquidada(Financeiro conta) {
        if (conta.getDataLiquidacao() != null) {
            throw new BusinessException("Não é possível alterar, excluir ou liquidar novamente uma conta liquidada");
        }
    }

    private StatusContaFinanceira determinarStatus(Financeiro conta) {
        if (conta.getDataLiquidacao() != null) {
            return StatusContaFinanceira.LIQUIDADA;
        }
        return conta.getDataVencimento().isBefore(LocalDate.now(clock))
                ? StatusContaFinanceira.ATRASADA
                : StatusContaFinanceira.PENDENTE;
    }

    private ContaPagarResponse paraContaPagar(Financeiro conta) {
        return new ContaPagarResponse(
                conta.getId(), conta.getFornecedor(), conta.getDescricao(), conta.getValor(),
                conta.getDataVencimento(), conta.getDataLiquidacao(), determinarStatus(conta));
    }

    private ContaReceberResponse paraContaReceber(Financeiro conta) {
        Aluguel aluguel = conta.getAluguel();
        return new ContaReceberResponse(
                conta.getId(),
                conta.getCliente().getId(),
                conta.getCliente().getNome(),
                aluguel == null ? null : aluguel.getId(),
                aluguel == null ? null : "Aluguel #" + aluguel.getId(),
                conta.getDescricao(),
                conta.getValor(),
                conta.getDataVencimento(),
                conta.getDataLiquidacao(),
                determinarStatus(conta));
    }

    private BigDecimal somar(TipoContaFinanceira tipo, LocalDate inicio, LocalDate fim) {
        BigDecimal valor = contaRepository.somarLiquidadasNoPeriodo(tipo, inicio, fim);
        return valor == null ? ZERO : valor;
    }

    private Map<YearMonth, BigDecimal> agruparPorMes(List<Financeiro> contas) {
        Map<YearMonth, BigDecimal> valores = new HashMap<>();
        for (Financeiro conta : contas) {
            YearMonth mes = YearMonth.from(conta.getDataLiquidacao());
            valores.merge(mes, conta.getValor(), BigDecimal::add);
        }
        return valores;
    }
}