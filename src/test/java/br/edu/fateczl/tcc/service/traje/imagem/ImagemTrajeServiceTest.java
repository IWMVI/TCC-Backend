package br.edu.fateczl.tcc.service.traje.imagem;

import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import br.edu.fateczl.tcc.util.TrajeDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImagemTrajeServiceTest {

    @Mock
    private TrajeRepository trajeRepository;

    private ImagemTrajeService service;
    private Traje traje;

    @BeforeEach
    void setUp() {
        service = new ImagemTrajeService(trajeRepository, new ImagemService());
        traje = TrajeDataBuilder.umTraje().buildEntity();
    }

    @Test
    void deveRetornarImagemQuandoTrajePossuiImagem() {
        String imagem = "data:image/png;base64,cGhvdG8=";
        traje.setImagemUrl(imagem);
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));

        assertEquals(Optional.of(imagem), service.buscarImagem(traje.getId()));
    }

    @Test
    void deveRetornarVazioQuandoTrajeNaoPossuiImagem() {
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));

        assertTrue(service.buscarImagem(traje.getId()).isEmpty());
    }

    @Test
    void deveFalharQuandoTrajeNaoExiste() {
        when(trajeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.buscarImagem(999L));
    }

    @Test
    void deveValidarEArmazenarImagem() {
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));
        byte[] conteudo = "foto".getBytes(StandardCharsets.UTF_8);

        Optional<String> resultado = service.salvarImagem(traje.getId(), conteudo, "image/png");

        assertEquals(Optional.of("data:image/png;base64,Zm90bw=="), resultado);
        assertEquals(resultado.orElseThrow(), traje.getImagemUrl());
        verify(trajeRepository).save(traje);
    }

    @Test
    void naoDeveArmazenarImagemComFormatoInvalido() {
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));
        byte[] conteudo = "foto".getBytes(StandardCharsets.UTF_8);

        assertTrue(service.salvarImagem(traje.getId(), conteudo, "image/tiff").isEmpty());
        verify(trajeRepository, never()).save(any(Traje.class));
    }

    @Test
    void deveRemoverImagemDoTraje() {
        traje.setImagemUrl("data:image/png;base64,cGhvdG8=");
        when(trajeRepository.findById(traje.getId())).thenReturn(Optional.of(traje));

        service.removerImagem(traje.getId());

        assertNull(traje.getImagemUrl());
        verify(trajeRepository).save(traje);
    }
}