package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.domain.auth.AuthAccount;
import br.edu.fateczl.tcc.domain.auth.PasswordResetToken;
import br.edu.fateczl.tcc.repository.auth.AuthAccountRepository;
import br.edu.fateczl.tcc.repository.auth.AuthSessionRepository;
import br.edu.fateczl.tcc.repository.auth.PasswordResetTokenRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    private static final String EMAIL = "equipe@example.com";
    private static final String PASSWORD = "SenhaSegura123";
    private static final String RECOVERY_MESSAGE =
            "Se o e-mail estiver cadastrado, você receberá instruções para redefinir sua senha.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthAccountRepository accountRepository;

    @Autowired
    private AuthSessionRepository sessionRepository;

    @Autowired
    private PasswordResetTokenRepository resetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Clock clock;

    @MockitoBean
    private JavaMailSender mailSender;

    @BeforeEach
    void limparContasDeAutenticacao() {
        resetTokenRepository.deleteAll();
        sessionRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void cadastroLoginConsultaSessaoLogoutEEndpointsDeNegocioPublicos() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"EQUIPE@example.com","name":"Equipe","password":"SenhaSegura123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody()))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"equipe@example.com","password":"senha-incorreta"}
                                """))
                .andExpect(status().isUnauthorized());

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"equipe@example.com","password":"SenhaSegura123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken = json(loginResult).get("accessToken").asText();
        assertNotNull(accessToken);

        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL));

        mockMvc.perform(post("/auth/logout").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk());
    }

    @Test
    void recuperacaoRedefineSenhaInvalidaSessaoETokenEEscondeExistenciaDoEmail() throws Exception {
        criarConta();

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nao-existe@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(RECOVERY_MESSAGE));
        verify(mailSender, never()).send(any(SimpleMailMessage.class));

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken = json(loginResult).get("accessToken").asText();

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"EQUIPE@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(RECOVERY_MESSAGE));

        org.mockito.ArgumentCaptor<SimpleMailMessage> messageCaptor =
                org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        Matcher tokenMatcher = Pattern.compile("token=([A-Za-z0-9_-]+)")
                .matcher(messageCaptor.getValue().getText());
        assertTrue(tokenMatcher.find());
        String resetToken = tokenMatcher.group(1);

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody(resetToken, "SenhaNova456")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(PASSWORD)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("SenhaNova456")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody(resetToken, "OutraSenha789")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tokenDeRecuperacaoExpiradoNaoPodeRedefinirSenha() throws Exception {
        criarConta();
        AuthAccount account = accountRepository.findByEmail(EMAIL).orElseThrow();
        String expiredToken = "token-expirado";
        resetTokenRepository.save(new PasswordResetToken(account, hashToken(expiredToken),
                LocalDateTime.now(clock).minusMinutes(1)));

        mockMvc.perform(post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody(expiredToken, "SenhaNova456")))
                .andExpect(status().isBadRequest());

        assertTrue(passwordEncoder.matches(PASSWORD,
                accountRepository.findByEmail(EMAIL).orElseThrow().getPasswordHash()));
    }

    private void criarConta() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody()))
                .andExpect(status().isCreated());
    }

    private String registerBody() throws Exception {
        return objectMapper.writeValueAsString(new RegisterBody(EMAIL, "Equipe", PASSWORD));
    }

    private String loginBody(String password) throws Exception {
        return objectMapper.writeValueAsString(new LoginBody(EMAIL, password));
    }

    private String resetBody(String token, String password) throws Exception {
        return objectMapper.writeValueAsString(new ResetBody(token, password));
    }

    private JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private String hashToken(String token) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private record RegisterBody(String email, String name, String password) {
    }

    private record LoginBody(String email, String password) {
    }

    private record ResetBody(String token, String password) {
    }
}