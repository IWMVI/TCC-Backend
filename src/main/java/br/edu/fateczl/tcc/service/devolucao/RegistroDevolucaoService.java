package br.edu.fateczl.tcc.service.devolucao;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoResponse;
import br.edu.fateczl.tcc.dto.devolucao.ItemDevolucaoRequest;
import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.exception.BusinessException;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumSet;

@Service
public class RegistroDevolucaoService {

    private final AluguelRepository aluguelRepository;
    private final TrajeRepository trajeRepository;
    private final DevolucaoService devolucaoService;
    private final CacheManager cacheManager;

    private static final EnumSet<StatusAluguel> STATUS_EM_ANDAMENTO =
            EnumSet.of(StatusAluguel.ATIVO, StatusAluguel.ATRASO);

    public RegistroDevolucaoService(AluguelRepository aluguelRepository,
                                    TrajeRepository trajeRepository,
                                    DevolucaoService devolucaoService,
                                    CacheManager cacheManager) {
        this.aluguelRepository = aluguelRepository;
        this.trajeRepository = trajeRepository;
        this.devolucaoService = devolucaoService;
        this.cacheManager = cacheManager;
    }

    public DevolucaoResponse registrarDevolucao(Aluguel aluguel, DevolucaoRequest dto) {
        if (!STATUS_EM_ANDAMENTO.contains(aluguel.getStatus())) {
            throw new BusinessException("Só é possível registrar devolução de aluguéis ATIVOS ou EM ATRASO");
        }

        if (dto.itens() != null) {
            for (ItemDevolucaoRequest itemDto : dto.itens()) {
                Traje traje = trajeRepository.findById(itemDto.trajeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Traje", itemDto.trajeId()));
                traje.setCondicao(itemDto.condicao());
                traje.setStatus(StatusTraje.DISPONIVEL);
                trajeRepository.save(traje);
                Cache cache = cacheManager.getCache(CacheNames.TRAJE);
                if (cache != null) {
                    cache.evict(itemDto.trajeId());
                }
            }
        }

        DevolucaoResponse devolucaoResponse = devolucaoService.criar(dto, aluguel);

        BigDecimal multa = dto.valorMulta() != null ? dto.valorMulta() : BigDecimal.ZERO;
        aluguel.setValorMulta(multa);
        if (multa.compareTo(BigDecimal.ZERO) > 0) {
            aluguel.setValorTotal(aluguel.getValorTotal().add(multa));
        }

        aluguel.setStatus(StatusAluguel.CONCLUIDO);
        aluguelRepository.save(aluguel);

        return devolucaoResponse;
    }
}