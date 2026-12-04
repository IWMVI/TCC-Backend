package br.edu.fateczl.tcc.service.devolucao;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoResponse;
import br.edu.fateczl.tcc.dto.devolucao.ItemDevolucaoRequest;
import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.enums.traje.CondicaoTraje;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistroDevolucaoServiceCacheTest {

    @Mock
    private AluguelRepository aluguelRepository;
    @Mock
    private TrajeRepository trajeRepository;
    @Mock
    private DevolucaoService devolucaoService;

    private CacheManager cacheManager;
    private RegistroDevolucaoService registroDevolucaoService;

    @BeforeEach
    void setUp() {
        cacheManager = new ConcurrentMapCacheManager(CacheNames.TRAJE);
        registroDevolucaoService = new RegistroDevolucaoService(
                aluguelRepository, trajeRepository, devolucaoService, cacheManager);
    }

    @Test
    void registrarDevolucaoEvictaCacheDeCadaTrajeDevolvido() {
        Cache cache = cacheManager.getCache(CacheNames.TRAJE);
        cache.put(10L, "valor-velho-10");
        cache.put(11L, "valor-velho-11");

        Traje traje10 = Traje.builder().id(10L).build();
        Traje traje11 = Traje.builder().id(11L).build();
        Aluguel aluguel = Aluguel.builder().id(1L).status(StatusAluguel.ATIVO)
                .valorTotal(BigDecimal.TEN).build();
        when(trajeRepository.findById(10L)).thenReturn(Optional.of(traje10));
        when(trajeRepository.findById(11L)).thenReturn(Optional.of(traje11));
        when(devolucaoService.criar(any(), any())).thenReturn(mock(DevolucaoResponse.class));

        DevolucaoRequest dto = new DevolucaoRequest(
                LocalDate.now(), null, BigDecimal.ZERO,
                List.of(
                        new ItemDevolucaoRequest(10L, CondicaoTraje.NOVO),
                        new ItemDevolucaoRequest(11L, CondicaoTraje.SEMINOVO)));

        registroDevolucaoService.registrarDevolucao(aluguel, dto);

        assertNull(cache.get(10L));
        assertNull(cache.get(11L));
    }
}