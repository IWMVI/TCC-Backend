package br.edu.fateczl.tcc.service.traje.imagem;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.repository.TrajeRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = {ImagemTrajeServiceCacheTest.TestConfig.class, ImagemTrajeService.class})
class ImagemTrajeServiceCacheTest {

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
        ImagemService imagemService() {
            return mock(ImagemService.class);
        }
    }

    @Autowired
    private ImagemTrajeService imagemTrajeService;
    @Autowired
    private TrajeRepository trajeRepository;
    @Autowired
    private ImagemService imagemService;
    @Autowired
    private CacheManager cacheManager;

    @Test
    void segundaChamadaNaoConsultaRepositorioQuandoImagemCacheada() {
        Traje traje = Traje.builder().id(1L).imagemUrl("data:image/png;base64,abc").build();
        when(trajeRepository.findById(1L)).thenReturn(Optional.of(traje));

        imagemTrajeService.buscarImagem(1L);
        imagemTrajeService.buscarImagem(1L);

        verify(trajeRepository, times(1)).findById(1L);
    }

    @Test
    void trajeSemImagemTambemFicaCacheado() {
        Traje traje = Traje.builder().id(2L).imagemUrl(null).build();
        when(trajeRepository.findById(2L)).thenReturn(Optional.of(traje));

        Optional<String> primeira = imagemTrajeService.buscarImagem(2L);
        Optional<String> segunda = imagemTrajeService.buscarImagem(2L);

        assertTrue(primeira.isEmpty());
        assertTrue(segunda.isEmpty());
        verify(trajeRepository, times(1)).findById(2L);
    }

    @Test
    void salvarImagemEvictaCacheDoTraje() {
        Traje traje = Traje.builder().id(3L).imagemUrl("data:image/png;base64,velha").build();
        when(trajeRepository.findById(3L)).thenReturn(Optional.of(traje));
        when(imagemService.converterParaBase64(any(), any())).thenReturn("data:image/png;base64,nova");
        when(imagemService.validarImagem(any())).thenReturn(true);

        imagemTrajeService.buscarImagem(3L);
        cacheManager.getCache(CacheNames.TRAJE).put(3L, "traje-antigo");
        imagemTrajeService.salvarImagem(3L, new byte[]{1}, "image/png");

        assertNull(cacheManager.getCache(CacheNames.TRAJE_IMAGEM).get(3L));
        assertNull(cacheManager.getCache(CacheNames.TRAJE).get(3L));
    }

    @Test
    void removerImagemEvictaCacheDoTraje() {
        Traje traje = Traje.builder().id(4L).imagemUrl("data:image/png;base64,abc").build();
        when(trajeRepository.findById(4L)).thenReturn(Optional.of(traje));

        imagemTrajeService.buscarImagem(4L);
        cacheManager.getCache(CacheNames.TRAJE).put(4L, "traje-antigo");
        imagemTrajeService.removerImagem(4L);

        assertNull(cacheManager.getCache(CacheNames.TRAJE_IMAGEM).get(4L));
        assertNull(cacheManager.getCache(CacheNames.TRAJE).get(4L));
    }
}