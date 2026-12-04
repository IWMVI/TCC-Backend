package br.edu.fateczl.tcc.service.traje.imagem;

import br.edu.fateczl.tcc.config.CacheNames;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ImagemTrajeService {

    private static final String RESOURCE = "Traje";

    private final TrajeRepository trajeRepository;
    private final ImagemService imagemService;

    public ImagemTrajeService(TrajeRepository trajeRepository, ImagemService imagemService) {
        this.trajeRepository = trajeRepository;
        this.imagemService = imagemService;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.TRAJE_IMAGEM, key = "#trajeId")
    public Optional<String> buscarImagem(Long trajeId) {
        return Optional.ofNullable(buscarOuFalhar(trajeId).getImagemUrl())
                .filter(imagem -> !imagem.isBlank());
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.TRAJE_IMAGEM, key = "#trajeId"),
            @CacheEvict(cacheNames = CacheNames.TRAJE, key = "#trajeId")
    })
    public Optional<String> salvarImagem(Long trajeId, byte[] bytes, String mimeType) {
        Traje traje = buscarOuFalhar(trajeId);
        String imagemBase64 = imagemService.converterParaBase64(bytes, mimeType);
        if (!imagemService.validarImagem(imagemBase64)) {
            return Optional.empty();
        }

        traje.setImagemUrl(imagemBase64);
        trajeRepository.save(traje);
        return Optional.of(imagemBase64);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.TRAJE_IMAGEM, key = "#trajeId"),
            @CacheEvict(cacheNames = CacheNames.TRAJE, key = "#trajeId")
    })
    public void removerImagem(Long trajeId) {
        Traje traje = buscarOuFalhar(trajeId);
        traje.setImagemUrl(null);
        trajeRepository.save(traje);
    }

    private Traje buscarOuFalhar(Long trajeId) {
        return trajeRepository.findById(trajeId)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, trajeId));
    }
}