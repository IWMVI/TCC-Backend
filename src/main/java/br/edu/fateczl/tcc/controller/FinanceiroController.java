package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.dto.financeiro.ContaPagarRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaPagarResponse;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberResponse;
import br.edu.fateczl.tcc.dto.financeiro.FluxoCaixaResponse;
import br.edu.fateczl.tcc.dto.financeiro.LiquidacaoFinanceiraRequest;
import br.edu.fateczl.tcc.dto.financeiro.VisaoGeralFinanceiraResponse;
import br.edu.fateczl.tcc.service.financeiro.FinanceiroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/financeiro")
public class FinanceiroController {

    private final FinanceiroService financeiroService;

    @PostMapping("/contas-pagar")
    public ResponseEntity<ContaPagarResponse> criarContaPagar(@Valid @RequestBody ContaPagarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeiroService.criarContaPagar(request));
    }

    @GetMapping("/contas-pagar")
    public ResponseEntity<List<ContaPagarResponse>> listarContasPagar() {
        return ResponseEntity.ok(financeiroService.listarContasPagar());
    }

    @GetMapping("/contas-pagar/{id}")
    public ResponseEntity<ContaPagarResponse> buscarContaPagar(@PathVariable Long id) {
        return ResponseEntity.ok(financeiroService.buscarContaPagar(id));
    }

    @PutMapping("/contas-pagar/{id}")
    public ResponseEntity<ContaPagarResponse> atualizarContaPagar(
            @PathVariable Long id,
            @Valid @RequestBody ContaPagarRequest request) {
        return ResponseEntity.ok(financeiroService.atualizarContaPagar(id, request));
    }

    @DeleteMapping("/contas-pagar/{id}")
    public ResponseEntity<Void> deletarContaPagar(@PathVariable Long id) {
        financeiroService.deletarContaPagar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/contas-pagar/{id}/liquidacao")
    public ResponseEntity<ContaPagarResponse> liquidarContaPagar(
            @PathVariable Long id,
            @RequestBody(required = false) LiquidacaoFinanceiraRequest request) {
        return ResponseEntity.ok(financeiroService.liquidarContaPagar(id,
                request == null ? null : request.dataLiquidacao()));
    }

    @PostMapping("/contas-receber")
    public ResponseEntity<ContaReceberResponse> criarContaReceber(@Valid @RequestBody ContaReceberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financeiroService.criarContaReceber(request));
    }

    @GetMapping("/contas-receber")
    public ResponseEntity<List<ContaReceberResponse>> listarContasReceber() {
        return ResponseEntity.ok(financeiroService.listarContasReceber());
    }

    @GetMapping("/contas-receber/{id}")
    public ResponseEntity<ContaReceberResponse> buscarContaReceber(@PathVariable Long id) {
        return ResponseEntity.ok(financeiroService.buscarContaReceber(id));
    }

    @PutMapping("/contas-receber/{id}")
    public ResponseEntity<ContaReceberResponse> atualizarContaReceber(
            @PathVariable Long id,
            @Valid @RequestBody ContaReceberRequest request) {
        return ResponseEntity.ok(financeiroService.atualizarContaReceber(id, request));
    }

    @DeleteMapping("/contas-receber/{id}")
    public ResponseEntity<Void> deletarContaReceber(@PathVariable Long id) {
        financeiroService.deletarContaReceber(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/contas-receber/{id}/liquidacao")
    public ResponseEntity<ContaReceberResponse> liquidarContaReceber(
            @PathVariable Long id,
            @RequestBody(required = false) LiquidacaoFinanceiraRequest request) {
        return ResponseEntity.ok(financeiroService.liquidarContaReceber(id,
                request == null ? null : request.dataLiquidacao()));
    }

    @GetMapping("/visao-geral")
    public ResponseEntity<VisaoGeralFinanceiraResponse> buscarVisaoGeral() {
        return ResponseEntity.ok(financeiroService.buscarVisaoGeral());
    }

    @GetMapping("/fluxo-caixa")
    public ResponseEntity<FluxoCaixaResponse> buscarFluxoCaixa(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return ResponseEntity.ok(financeiroService.buscarFluxoCaixa(inicio, fim));
    }
}