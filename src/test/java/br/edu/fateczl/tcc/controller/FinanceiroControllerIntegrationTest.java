package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.dto.financeiro.ContaPagarRequest;
import br.edu.fateczl.tcc.dto.financeiro.ContaReceberRequest;
import br.edu.fateczl.tcc.dto.financeiro.LiquidacaoFinanceiraRequest;
import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.enums.aluguel.TipoOcasiao;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import br.edu.fateczl.tcc.repository.ClienteRepository;
import br.edu.fateczl.tcc.repository.FinanceiroRepository;
import br.edu.fateczl.tcc.util.ClienteDataBuilder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(FinanceiroControllerIntegrationTest.FixedClockConfiguration.class)
@Transactional
class FinanceiroControllerIntegrationTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 3);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinanceiroRepository contaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AluguelRepository aluguelRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Cliente cliente;

    @BeforeEach
    void setup() {
        contaRepository.deleteAll();
        aluguelRepository.deleteAll();
        clienteRepository.deleteAll();
        cliente = criarCliente("Mariana Alves", "12345678901", "mariana@email.com");
    }

    @Test
    void deveCriarConsultarAtualizarEExcluirContaPagar() throws Exception {
        MvcResult criada = criarContaPagar("Tecidos Bella Vista", "Compra de tecidos", "1280.00", HOJE.plusDays(2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andReturn();
        Long id = idDaResposta(criada);

        assertEquals(1, contaRepository.count());

        mockMvc.perform(get("/financeiro/contas-pagar/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fornecedor").value("Tecidos Bella Vista"));

        ContaPagarRequest atualizada = new ContaPagarRequest(
                "Aviamentos São Jorge", "Botões e zíperes", new BigDecimal("340.50"), HOJE.plusDays(5));
        mockMvc.perform(put("/financeiro/contas-pagar/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Botões e zíperes"));

        mockMvc.perform(get("/financeiro/contas-pagar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valor").value(340.50));

        mockMvc.perform(delete("/financeiro/contas-pagar/{id}", id))
                .andExpect(status().isNoContent());
        assertEquals(0, contaRepository.count());
    }

    @Test
    void deveRejeitarValorFinanceiroNegativoOuComMaisDeDuasCasas() throws Exception {
        ContaPagarRequest negativo = new ContaPagarRequest(
                "Fornecedor", "Descrição", new BigDecimal("-1.00"), HOJE);
        mockMvc.perform(post("/financeiro/contas-pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negativo)))
                .andExpect(status().isBadRequest());

        ContaPagarRequest precisaoInvalida = new ContaPagarRequest(
                "Fornecedor", "Descrição", new BigDecimal("1.001"), HOJE);
        mockMvc.perform(post("/financeiro/contas-pagar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precisaoInvalida)))
                .andExpect(status().isBadRequest());
        assertEquals(0, contaRepository.count());
    }

    @Test
    void deveVincularContaReceberAoClienteEAluguelDoMesmoCliente() throws Exception {
        Aluguel aluguel = aluguelRepository.save(new Aluguel(
                null, HOJE.minusDays(10), HOJE.minusDays(2), HOJE.plusDays(2),
                new BigDecimal("450.00"), BigDecimal.ZERO, null,
                StatusAluguel.ATIVO, TipoOcasiao.FORMATURA, cliente));

        ContaReceberRequest request = new ContaReceberRequest(
                cliente.getId(), aluguel.getId(), "Aluguel do traje", new BigDecimal("450.00"), HOJE.plusDays(5));
        mockMvc.perform(post("/financeiro/contas-receber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cliente").value("Mariana Alves"))
                .andExpect(jsonPath("$.referencia").value("Aluguel #" + aluguel.getId()));

        Cliente outroCliente = criarCliente("Carlos Eduardo", "12345678902", "carlos@email.com");
        ContaReceberRequest aluguelDeOutroCliente = new ContaReceberRequest(
                outroCliente.getId(), aluguel.getId(), "Aluguel incompatível", new BigDecimal("10.00"), HOJE);
        mockMvc.perform(post("/financeiro/contas-receber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aluguelDeOutroCliente)))
                .andExpect(status().isBadRequest());

        assertEquals(1, contaRepository.count());
    }

    @Test
    void deveConsultarAtualizarEExcluirContaReceber() throws Exception {
        Long id = criarContaReceber("450.00", HOJE.plusDays(5), null);

        mockMvc.perform(get("/financeiro/contas-receber/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(cliente.getId()));

        ContaReceberRequest atualizada = new ContaReceberRequest(
                cliente.getId(), null, "Multa de devolução", new BigDecimal("45.00"), HOJE.plusDays(2));
        mockMvc.perform(put("/financeiro/contas-receber/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Multa de devolução"))
                .andExpect(jsonPath("$.valor").value(45.00));

        mockMvc.perform(delete("/financeiro/contas-receber/{id}", id))
                .andExpect(status().isNoContent());
        assertEquals(0, contaRepository.count());
    }

    @Test
    void deveDerivarSituacaoPeloVencimentoEManterVencimentoDeHojePendente() throws Exception {
        criarContaPagar("Fornecedor", "Conta vencida", "25.00", HOJE.minusDays(1));
        criarContaPagar("Fornecedor", "Vence hoje", "15.00", HOJE);

        mockMvc.perform(get("/financeiro/contas-pagar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ATRASADA"))
                .andExpect(jsonPath("$[1].status").value("PENDENTE"));
    }

    @Test
    void deveLiquidarUmaUnicaVezEImpedirAlteracaoExclusaoOuDataFutura() throws Exception {
        Long id = idDaResposta(criarContaPagar("Lavanderia Ipê", "Limpeza", "620.00", HOJE)
                .andExpect(status().isCreated())
                .andReturn());

        liquidarContaPagar(id, HOJE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LIQUIDADA"))
                .andExpect(jsonPath("$.dataLiquidacao").value(HOJE.toString()));

        liquidarContaPagar(id, HOJE)
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/financeiro/contas-pagar/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ContaPagarRequest(
                                "Lavanderia Ipê", "Alteração", new BigDecimal("620.00"), HOJE))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/financeiro/contas-pagar/{id}", id))
                .andExpect(status().isBadRequest());

        Long outraId = idDaResposta(criarContaPagar("Fornecedor", "Conta futura", "10.00", HOJE.plusDays(1))
                .andExpect(status().isCreated())
                .andReturn());
        liquidarContaPagar(outraId, HOJE.plusDays(1))
                .andExpect(status().isBadRequest());
        assertNull(contaRepository.findById(outraId).orElseThrow().getDataLiquidacao());
    }

    @Test
    void deveSomarValoresLiquidadosEPreencherMesesSemMovimentoNosRelatorios() throws Exception {
        Long receitaDezembro = criarContaReceber("100.00", HOJE.minusDays(2), null);
        liquidarContaReceber(receitaDezembro, LocalDate.of(2026, 12, 1)).andExpect(status().isOk());

        Long despesaDezembro = idDaResposta(criarContaPagar("Fornecedor", "Despesa dezembro", "30.00", HOJE)
                .andExpect(status().isCreated())
                .andReturn());
        liquidarContaPagar(despesaDezembro, LocalDate.of(2026, 12, 2)).andExpect(status().isOk());
        Long despesaId = idDaResposta(criarContaPagar("Fornecedor", "Despesa novembro", "40.00", HOJE)
                .andExpect(status().isCreated())
                .andReturn());
        liquidarContaPagar(despesaId, LocalDate.of(2026, 11, 30)).andExpect(status().isOk());

        criarContaReceber("70.00", HOJE.minusDays(3), LocalDate.of(2026, 11, 30));
        criarContaReceber("50.00", HOJE.minusDays(3), null);

        mockMvc.perform(get("/financeiro/visao-geral"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receitaNoMes").value(100.00))
                .andExpect(jsonPath("$.despesasNoMes").value(30.00))
                .andExpect(jsonPath("$.saldoLiquido").value(70.00))
                .andExpect(jsonPath("$.aReceberEmAtraso").value(50.00));

        mockMvc.perform(get("/financeiro/fluxo-caixa")
                        .param("inicio", "2026-11-01")
                        .param("fim", "2027-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meses.length()").value(3))
                .andExpect(jsonPath("$.meses[0].mes").value(11))
                .andExpect(jsonPath("$.meses[0].entradas").value(70.00))
                .andExpect(jsonPath("$.meses[0].saidas").value(40.00))
                .andExpect(jsonPath("$.meses[1].mes").value(12))
                .andExpect(jsonPath("$.meses[1].entradas").value(100.00))
                .andExpect(jsonPath("$.meses[1].saidas").value(30.00))
                .andExpect(jsonPath("$.meses[2].mes").value(1))
                .andExpect(jsonPath("$.meses[2].entradas").value(0.00))
                .andExpect(jsonPath("$.meses[2].saidas").value(0.00));
    }

    @Test
    void deveRejeitarIntervaloDeFluxoInvertidoEIdDeOutraCategoria() throws Exception {
        Long pagarId = idDaResposta(criarContaPagar("Fornecedor", "Conta", "10.00", HOJE)
                .andExpect(status().isCreated())
                .andReturn());

        mockMvc.perform(get("/financeiro/fluxo-caixa")
                        .param("inicio", "2026-12-31")
                        .param("fim", "2026-12-01"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/financeiro/contas-receber/{id}", pagarId))
                .andExpect(status().isNotFound());
    }

    private org.springframework.test.web.servlet.ResultActions criarContaPagar(
            String fornecedor, String descricao, String valor, LocalDate vencimento) throws Exception {
        ContaPagarRequest request = new ContaPagarRequest(
                fornecedor, descricao, new BigDecimal(valor), vencimento);
        return mockMvc.perform(post("/financeiro/contas-pagar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    private org.springframework.test.web.servlet.ResultActions liquidarContaPagar(Long id, LocalDate data) throws Exception {
        return mockMvc.perform(post("/financeiro/contas-pagar/{id}/liquidacao", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LiquidacaoFinanceiraRequest(data))));
    }

    private org.springframework.test.web.servlet.ResultActions liquidarContaReceber(Long id, LocalDate data) throws Exception {
        return mockMvc.perform(post("/financeiro/contas-receber/{id}/liquidacao", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LiquidacaoFinanceiraRequest(data))));
    }

    private Long criarContaReceber(String valor, LocalDate vencimento, LocalDate dataLiquidacao) throws Exception {
        ContaReceberRequest request = new ContaReceberRequest(
                cliente.getId(), null, "Conta de aluguel", new BigDecimal(valor), vencimento);
        MvcResult result = mockMvc.perform(post("/financeiro/contas-receber")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        Long id = idDaResposta(result);
        if (dataLiquidacao != null) {
            liquidarContaReceber(id, dataLiquidacao).andExpect(status().isOk());
        }
        return id;
    }


    private Long idDaResposta(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private Cliente criarCliente(String nome, String cpf, String email) {
        return clienteRepository.save(ClienteDataBuilder.umCliente()
                .comId(null)
                .comNome(nome)
                .comCpfCnpj(cpf)
                .comEmail(email)
                .buildEntity());
    }

    @TestConfiguration
    static class FixedClockConfiguration {

        @Bean
        @Primary
        Clock financialTestClock() {
            return Clock.fixed(Instant.parse("2026-12-03T12:00:00Z"), ZoneOffset.UTC);
        }
    }
}