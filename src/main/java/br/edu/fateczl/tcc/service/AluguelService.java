package br.edu.fateczl.tcc.service;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.domain.aluguel.ItemAluguel;
import br.edu.fateczl.tcc.dto.aluguel.AluguelFiltroRequest;
import br.edu.fateczl.tcc.dto.aluguel.AluguelRequest;
import br.edu.fateczl.tcc.dto.aluguel.AluguelResponse;
import br.edu.fateczl.tcc.dto.aluguel.AluguelUpdateRequest;
import br.edu.fateczl.tcc.dto.aluguel.ItemAluguelRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoResponse;
import br.edu.fateczl.tcc.specification.AluguelSpecification;
import org.springframework.data.jpa.domain.Specification;
import br.edu.fateczl.tcc.enums.StatusAluguel;
import br.edu.fateczl.tcc.exception.BusinessException;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.mapper.AluguelMapper;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.ClienteRepository;
import br.edu.fateczl.tcc.repository.ItemAluguelRepository;
import br.edu.fateczl.tcc.service.aluguel.CalculadoraValorAluguel;
import br.edu.fateczl.tcc.service.aluguel.DisponibilidadeAluguel;
import br.edu.fateczl.tcc.service.aluguel.StatusPrazoAluguel;
import br.edu.fateczl.tcc.service.devolucao.RegistroDevolucaoService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

@Service
public class AluguelService {

    private final AluguelRepository aluguelRepository;
    private final ClienteRepository clienteRepository;
    private final ItemAluguelRepository itemAluguelRepository;
    private final DisponibilidadeAluguel disponibilidade;
    private final CalculadoraValorAluguel calculadora;
    private final StatusPrazoAluguel statusPrazo;
    private final RegistroDevolucaoService registroDevolucao;

    private static final String RESOURCE_ALUGUEL = "Aluguel";
    private static final String RESOURCE_CLIENTE = "Cliente";
    private static final EnumSet<StatusAluguel> STATUS_EM_ANDAMENTO =
            EnumSet.of(StatusAluguel.ATIVO, StatusAluguel.ATRASO);

    public AluguelService(AluguelRepository aluguelRepository,
                          ClienteRepository clienteRepository,
                          ItemAluguelRepository itemAluguelRepository,
                          DisponibilidadeAluguel disponibilidade,
                          CalculadoraValorAluguel calculadora,
                          StatusPrazoAluguel statusPrazo,
                          RegistroDevolucaoService registroDevolucao) {
        this.aluguelRepository = aluguelRepository;
        this.clienteRepository = clienteRepository;
        this.itemAluguelRepository = itemAluguelRepository;
        this.disponibilidade = disponibilidade;
        this.calculadora = calculadora;
        this.statusPrazo = statusPrazo;
        this.registroDevolucao = registroDevolucao;
    }


    // ===============================
    // CREATE
    // ===============================
    @Transactional
    public AluguelResponse criar(AluguelRequest dto) {
        Cliente cliente = buscarClienteOuFalhar(dto.clienteId());
        disponibilidade.validarDatas(dto.dataRetirada(), dto.dataDevolucao());

        // Criar aluguel (sem itens ainda)
        Aluguel aluguel = AluguelMapper.toEntity(dto, cliente);
        aluguel.setStatus(StatusAluguel.ATIVO);

        // Criar itens
        List<ItemAluguel> itens = disponibilidade.criarItens(dto.itens(), aluguel, null);
        aluguel.getItens().addAll(itens);

        aluguel.setValorTotal(calculadora.calcular(itens, dto.valorDesconto()));
        aluguel.setValorMulta(BigDecimal.ZERO);

        aluguelRepository.save(aluguel);
        return AluguelMapper.toResponse(aluguel);
    }


    // ===============================
    // UPDATE
    // ===============================
    @Transactional
    public AluguelResponse atualizar(Long id, AluguelUpdateRequest dto) {
        Aluguel aluguel = buscarAluguelOuFalhar(id);

        if (!STATUS_EM_ANDAMENTO.contains(aluguel.getStatus())) {
            throw new BusinessException("Só é possível alterar aluguéis ATIVOS ou EM ATRASO");
        }

        disponibilidade.validarDatas(dto.dataRetirada(), dto.dataDevolucao());
        statusPrazo.atualizar(aluguel, dto.dataDevolucao());

        // Validar conflito com os NOVOS itens do DTO
        for (ItemAluguelRequest itemDto : dto.itens()) {
            disponibilidade.validarPeriodo(
                    itemDto.trajeId(),
                    dto.dataRetirada(),
                    dto.dataDevolucao(),
                    aluguel.getId()
            );
        }

        // Atualizar dados do aluguel (sem itens, para evitar quebra do orphan removal)
        AluguelMapper.updateEntity(aluguel, dto);

        // Criar novos itens e recalcular o valor total
        List<ItemAluguel> itensAtualizados = disponibilidade.criarItens(dto.itens(), aluguel, aluguel.getId());

        // Atualizar a lista de itens no aluguel, removendo os órfãos
        aluguel.getItens().clear();  // Limpa os itens antigos
        aluguel.getItens().addAll(itensAtualizados);  // Adiciona os novos itens

        aluguel.setValorTotal(calculadora.calcular(itensAtualizados, dto.valorDesconto()));

        aluguelRepository.save(aluguel);
        return AluguelMapper.toResponse(aluguel);
    }


    // ===============================
    // READ - por ID
    // ===============================
    @Transactional
    public AluguelResponse buscarPorId(Long id) {
        Aluguel aluguel = buscarAluguelOuFalhar(id);
        statusPrazo.sincronizar(aluguel);
        aluguelRepository.save(aluguel);
        return AluguelMapper.toResponse(aluguel);
    }


    // ===============================
    // READ - todos
    // ===============================
    @Transactional(readOnly = true)
    public List<AluguelResponse> listarTodos() {
        return mapearAlugueis(aluguelRepository.findAll());
    }


    // ===============================
    // READ - com filtros
    // ===============================
    @Transactional
    public List<AluguelResponse> listarComFiltros(AluguelFiltroRequest filtro) {
        statusPrazo.sincronizarTodos();
        Specification<Aluguel> specification = Specification
                .where(AluguelSpecification.comStatus(filtro.status()))
                .and(AluguelSpecification.comNomeCliente(filtro.nomeCliente()))
                .and(AluguelSpecification.comDataRetiradaEntre(filtro.dataRetiradaInicio(), filtro.dataRetiradaFim()))
                .and(AluguelSpecification.comOcasiao(filtro.ocasiao()));

        return mapearAlugueis(aluguelRepository.findAll(specification));
    }


    // ===============================
    // READ - aluguel ativo por traje
    // ===============================
    @Transactional(readOnly = true)
    public AluguelResponse buscarAtivoByTrajeId(Long trajeId) {
        ItemAluguel item = itemAluguelRepository.findAtivoByTrajeId(trajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluguel ativo para o traje", trajeId));
        return AluguelMapper.toResponse(item.getAluguel());
    }


    // ===============================
    // DELETE
    // ===============================
    @Transactional
    public void deletar(Long id) {
        aluguelRepository.delete(buscarAluguelOuFalhar(id));
    }


    // ===============================
    // DEVOLUCAO
    // ===============================
    @Transactional
    public DevolucaoResponse registrarDevolucao(Long aluguelId, DevolucaoRequest dto) {
        return registroDevolucao.registrarDevolucao(buscarAluguelOuFalhar(aluguelId), dto);
    }


    // ===============================
    // HELPERS
    // ===============================
    private List<AluguelResponse> mapearAlugueis(List<Aluguel> alugueis) {
        List<AluguelResponse> respostas = new ArrayList<>();
        for (Aluguel aluguel : alugueis) {
            respostas.add(AluguelMapper.toResponse(aluguel));
        }
        return Collections.unmodifiableList(respostas);
    }

    private Aluguel buscarAluguelOuFalhar(Long id) {
        return aluguelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_ALUGUEL, id));
    }

    private Cliente buscarClienteOuFalhar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_CLIENTE, id));
    }
}
