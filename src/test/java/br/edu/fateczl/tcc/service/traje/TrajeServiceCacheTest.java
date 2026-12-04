package br.edu.fateczl.tcc.service.traje;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.repository.ItemAluguelRepository;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import br.edu.fateczl.tcc.util.TrajeDataBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = {TrajeServiceCacheTest.TestConfig.class, TrajeService.class})
class TrajeServiceCacheTest {

    @Configuration
    @EnableCaching
    static class TestConfig {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(CacheNames.TRAJE, CacheNames.TRAJE_IMAGEM);
        }

        @Bean
        TrajeRepository trajeRepository() {
            return mock(TrajeRepository.class);
        }

        @Bean
        ItemAluguelRepository itemAluguelRepository() {
            return mock(ItemAluguelRepository.class);
        }
    }

    @Autowired
    private TrajeService trajeService;
    @Autowired
    private TrajeRepository trajeRepository;
    @Autowired
    private CacheManager cacheManager;

    @Test
    void segundaChamadaNaoConsultaRepositorioQuandoCacheado() {
        Traje traje = TrajeDataBuilder.umTraje().buildEntity();
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));

        trajeService.buscarPorId(traje.getId());
        trajeService.buscarPorId(traje.getId());

        verify(trajeRepository, times(1)).findById(traje.getId());
    }

    @Test
    void atualizarEvictaTrajeETrajeImagem() {
        Traje traje = TrajeDataBuilder.umTraje().buildEntity();
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));
        cacheManager.getCache(CacheNames.TRAJE).put(traje.getId(), "valor-velho");
        cacheManager.getCache(CacheNames.TRAJE_IMAGEM).put(traje.getId(), "imagem-velha");

        trajeService.atualizar(traje.getId(), TrajeDataBuilder.umTraje().buildRequest());

        assertNull(cacheManager.getCache(CacheNames.TRAJE).get(traje.getId()));
        assertNull(cacheManager.getCache(CacheNames.TRAJE_IMAGEM).get(traje.getId()));
    }

    @Test
    void deletarEvictaTrajeETrajeImagem() {
        Traje traje = TrajeDataBuilder.umTraje().buildEntity();
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));
        cacheManager.getCache(CacheNames.TRAJE).put(traje.getId(), "valor-velho");
        cacheManager.getCache(CacheNames.TRAJE_IMAGEM).put(traje.getId(), "imagem-velha");

        trajeService.deletar(traje.getId());

        assertNull(cacheManager.getCache(CacheNames.TRAJE).get(traje.getId()));
        assertNull(cacheManager.getCache(CacheNames.TRAJE_IMAGEM).get(traje.getId()));
    }
}