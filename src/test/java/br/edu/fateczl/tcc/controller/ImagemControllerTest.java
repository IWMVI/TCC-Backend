package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.service.traje.imagem.ImagemTrajeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ImagemController.class)
@DisplayName("Testes de comportamento do ImagemController")
class ImagemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ImagemTrajeService imagemTrajeService;

    @Nested
    @DisplayName("Buscar imagem - GET /trajes/imagem")
    class BuscarImagem {

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 200 com imagem quando traje existir")
        void deve_retornar_200_com_imagem_quando_traje_existir() throws Exception {
            when(imagemTrajeService.buscarImagem(1L))
                    .thenReturn(Optional.of("data:image/png;base64,ABC123"));

            mockMvc.perform(get("/trajes/imagem")
                            .param("trajeId", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.imagemUrl").exists());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 404 quando traje nao existir")
        void deve_retornar_404_quando_traje_nao_existir() throws Exception {
            when(imagemTrajeService.buscarImagem(999L))
                    .thenThrow(new ResourceNotFoundException("Traje", 999L));

            mockMvc.perform(get("/trajes/imagem")
                            .param("trajeId", "999"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 404 quando traje nao tem imagem")
        void deve_retornar_404_quando_traje_nao_tem_imagem() throws Exception {
            when(imagemTrajeService.buscarImagem(1L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/trajes/imagem")
                            .param("trajeId", "1"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Adicionar imagem - POST /trajes/imagem")
    class AdicionarImagem {

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 400 quando imagem invalida")
        void deve_retornar_400_quando_imagem_invalida() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "imagem", "test.png", "image/png", "test".getBytes(StandardCharsets.UTF_8));

            when(imagemTrajeService.salvarImagem(eq(1L), any(byte[].class), eq("image/png")))
                    .thenReturn(Optional.empty());

            mockMvc.perform(multipart("/trajes/imagem")
                            .file(file)
                            .param("trajeId", "1")
                            .with(csrf()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erro").exists());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 200 quando imagem for valida")
        void deve_retornar_200_quando_imagem_for_valida() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "imagem", "test.png", "image/png", "test".getBytes(StandardCharsets.UTF_8));

            when(imagemTrajeService.salvarImagem(eq(1L), any(byte[].class), eq("image/png")))
                    .thenReturn(Optional.of("data:image/png;base64,dGVzdA=="));

            mockMvc.perform(multipart("/trajes/imagem")
                            .file(file)
                            .param("trajeId", "1")
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.imagemUrl").exists());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 200 ao atualizar imagem")
        void deve_retornar_200_ao_atualizar_imagem() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "imagem", "test.png", "image/png", "test".getBytes(StandardCharsets.UTF_8));
            when(imagemTrajeService.salvarImagem(eq(1L), any(byte[].class), eq("image/png")))
                    .thenReturn(Optional.of("data:image/png;base64,dGVzdA=="));

            mockMvc.perform(multipart("/trajes/imagem")
                            .file(file)
                            .param("trajeId", "1")
                            .with(request -> {
                                request.setMethod("PUT");
                                return request;
                            })
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.imagemUrl").exists());
        }
    }

    @Nested
    @DisplayName("Remover imagem - DELETE /trajes/imagem")
    class RemoverImagem {

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 204 ao remover imagem")
        void deve_retornar_204_ao_remover_imagem() throws Exception {
            mockMvc.perform(delete("/trajes/imagem")
                            .param("trajeId", "1")
                            .with(csrf()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @WithMockUser
        @DisplayName("Deve retornar 404 quando traje nao existir")
        void deve_retornar_404_quando_traje_nao_existir() throws Exception {
            org.mockito.Mockito.doThrow(new ResourceNotFoundException("Traje", 999L))
                    .when(imagemTrajeService).removerImagem(999L);

            mockMvc.perform(delete("/trajes/imagem")
                            .param("trajeId", "999")
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }
}
