package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.service.traje.imagem.ImagemTrajeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/trajes/imagem")
public class ImagemController {

    private final ImagemTrajeService imagemTrajeService;

    public ImagemController(ImagemTrajeService imagemTrajeService) {
        this.imagemTrajeService = imagemTrajeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> buscarImagem(@RequestParam("trajeId") Long trajeId) {
        Optional<String> imagemUrl = imagemTrajeService.buscarImagem(trajeId);
        if (imagemUrl.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of("imagemUrl", imagemUrl.orElseThrow()));
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> adicionarImagem(
            @RequestParam("trajeId") Long trajeId,
            @RequestParam("imagem") MultipartFile file) throws IOException {

        Optional<String> imagemUrl = imagemTrajeService.salvarImagem(
                trajeId, file.getBytes(), file.getContentType());
        if (imagemUrl.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Imagem inválida ou muito grande (máximo 5MB)"));
        }

        return ResponseEntity.ok(Map.of("imagemUrl", imagemUrl.orElseThrow()));
    }

    @PutMapping
    public ResponseEntity<Map<String, String>> atualizarImagem(
            @RequestParam("trajeId") Long trajeId,
            @RequestParam("imagem") MultipartFile file) throws IOException {
        
        return adicionarImagem(trajeId, file);
    }

    @DeleteMapping
    public ResponseEntity<Void> removerImagem(@RequestParam("trajeId") Long trajeId) {
        imagemTrajeService.removerImagem(trajeId);
        return ResponseEntity.noContent().build();
    }
}
