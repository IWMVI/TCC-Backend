package br.edu.fateczl.tcc.service.traje;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.dto.traje.PeriodoAlugadoResponse;
import br.edu.fateczl.tcc.dto.traje.TrajeRequest;
import br.edu.fateczl.tcc.dto.traje.TrajeResponse;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.enums.traje.TamanhoTraje;
import br.edu.fateczl.tcc.enums.traje.TipoTraje;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.mapper.TrajeMapper;
import br.edu.fateczl.tcc.repository.ItemAluguelRepository;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import br.edu.fateczl.tcc.specification.TrajeSpecification;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TrajeService {

    private final TrajeRepository trajeRepository;
    private final ItemAluguelRepository itemAluguelRepository;
    private static final String RESOURCE = "Traje";

    public TrajeService(TrajeRepository trajeRepository, ItemAluguelRepository itemAluguelRepository) {
        this.trajeRepository = trajeRepository;
        this.itemAluguelRepository = itemAluguelRepository;
    }

    // ===============================
    // CREATE
    // ===============================
    public TrajeResponse criar(TrajeRequest dto) {
        Traje traje = TrajeMapper.toEntity(dto);
        trajeRepository.save(traje);
        return TrajeMapper.toResponse(traje);
    }

    // ===============================
    // READ - por ID
    // ===============================
    @Cacheable(cacheNames = CacheNames.TRAJE, key = "#id")
    public TrajeResponse buscarPorId(Long id) {
        return TrajeMapper.toResponse(buscarOuFalhar(id));
    }

    // ===============================
    // READ - listagem com paginação
    // ===============================
    public Page<TrajeResponse> listarPaginado(int pagina, int tamanho) {
        Pageable pageable = Pageable.ofSize(tamanho).withPage(pagina);
        return trajeRepository.findAll(pageable).map(TrajeMapper::toResponse);
    }

    // ===============================
    // READ - filtros
    // ===============================
    public List<TrajeResponse> buscarPorNomeOuDescricao(String termo) {
        return trajeRepository.buscarPorNomeOuDescricao(termo).stream()
                .map(TrajeMapper::toResponse)
                .toList();
    }

    public List<TrajeResponse> buscarPorFaixaPreco(BigDecimal min, BigDecimal max) {
        return trajeRepository.findByFaixaDePreco(min, max).stream()
                .map(TrajeMapper::toResponse)
                .toList();
    }

    public List<TrajeResponse> buscar(StatusTraje status, SexoEnum genero, TipoTraje tipo, TamanhoTraje tamanho) {
        Specification<Traje> spec = TrajeSpecification.comFiltros(status, genero, tipo, tamanho, null);

        return trajeRepository.findAll(spec).stream()
                .map(TrajeMapper::toResponse)
                .toList();
    }

    public Page<TrajeResponse> buscar(
            StatusTraje status,
            SexoEnum genero,
            TipoTraje tipo,
            TamanhoTraje tamanho,
            Pageable pageable) {

        Specification<Traje> spec = TrajeSpecification.comFiltros(status, genero, tipo, tamanho, null);

        return trajeRepository.findAll(spec, pageable).map(TrajeMapper::toResponse);
    }

    public Page<TrajeResponse> buscar(
            StatusTraje status,
            SexoEnum genero,
            TipoTraje tipo,
            TamanhoTraje tamanho,
            String busca,
            Pageable pageable) {

        Specification<Traje> spec = TrajeSpecification.comFiltros(status, genero, tipo, tamanho, busca);

        return trajeRepository.findAll(spec, pageable).map(TrajeMapper::toResponse);
    }

    // ===============================
    // READ - períodos alugados
    // ===============================
    public List<PeriodoAlugadoResponse> buscarPeriodosAlugados(Long trajeId) {
        buscarOuFalhar(trajeId); // garante que o traje existe
        return itemAluguelRepository.findPeriodosAlugadosByTrajeId(trajeId).stream()
                .map(row -> new PeriodoAlugadoResponse((LocalDate) row[0], (LocalDate) row[1]))
                .toList();
    }

    // ===============================
    // UPDATE
    // ===============================
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.TRAJE, key = "#id"),
            @CacheEvict(cacheNames = CacheNames.TRAJE_IMAGEM, key = "#id")
    })
    public TrajeResponse atualizar(Long id, TrajeRequest dto) {
        Traje traje = buscarOuFalhar(id);
        TrajeMapper.updateEntity(traje, dto);
        trajeRepository.save(traje);
        return TrajeMapper.toResponse(traje);
    }

    // ===============================
    // DELETE
    // ===============================
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.TRAJE, key = "#id"),
            @CacheEvict(cacheNames = CacheNames.TRAJE_IMAGEM, key = "#id")
    })
    public void deletar(Long id) {
        trajeRepository.delete(buscarOuFalhar(id));
    }

    // ===============================
    // HELPERS
    // ===============================
    private Traje buscarOuFalhar(Long id) {
        return trajeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
    }
}