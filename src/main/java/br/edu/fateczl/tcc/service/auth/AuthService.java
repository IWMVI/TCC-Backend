package br.edu.fateczl.tcc.service.auth;

import br.edu.fateczl.tcc.domain.auth.AuthAccount;
import br.edu.fateczl.tcc.domain.auth.AuthSession;
import br.edu.fateczl.tcc.domain.auth.PasswordResetToken;
import br.edu.fateczl.tcc.dto.auth.AuthAccountResponse;
import br.edu.fateczl.tcc.dto.auth.AuthResponse;
import br.edu.fateczl.tcc.dto.auth.ForgotPasswordRequest;
import br.edu.fateczl.tcc.dto.auth.LoginRequest;
import br.edu.fateczl.tcc.dto.auth.MessageResponse;
import br.edu.fateczl.tcc.dto.auth.RegisterRequest;
import br.edu.fateczl.tcc.dto.auth.ResetPasswordRequest;
import br.edu.fateczl.tcc.exception.AuthException;
import br.edu.fateczl.tcc.repository.auth.AuthAccountRepository;
import br.edu.fateczl.tcc.repository.auth.AuthSessionRepository;
import br.edu.fateczl.tcc.repository.auth.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class AuthService {

    private static final Duration SESSION_TTL = Duration.ofHours(8);
    private static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(30);
    private static final String RECOVERY_MESSAGE =
            "Se o e-mail estiver cadastrado, você receberá instruções para redefinir sua senha.";
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AuthAccountRepository accountRepository;
    private final AuthSessionRepository sessionRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final Clock clock;
    private final String passwordResetUrl;
    private final String emailFrom;

    public AuthService(AuthAccountRepository accountRepository,
                       AuthSessionRepository sessionRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JavaMailSender mailSender,
                       Clock authClock,
                       @Value("${app.auth.password-reset-url}") String passwordResetUrl,
                       @Value("${app.auth.email-from}") String emailFrom) {
        this.accountRepository = accountRepository;
        this.sessionRepository = sessionRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.clock = authClock;
        this.passwordResetUrl = passwordResetUrl;
        this.emailFrom = emailFrom;
    }

    @Transactional
    public AuthAccountResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (accountRepository.existsByEmail(email)) {
            throw new AuthException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        validatePasswordLength(request.password());
        AuthAccount account = new AuthAccount(email, request.name().trim(),
                passwordEncoder.encode(request.password()), LocalDateTime.now(clock));
        return toResponse(accountRepository.save(account));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
        }
        Optional<AuthAccount> accountResult = accountRepository.findByEmail(normalizeEmail(request.email()));
        if (accountResult.isEmpty() || !passwordEncoder.matches(request.password(), accountResult.get().getPasswordHash())) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
        }

        AuthAccount account = accountResult.get();
        LocalDateTime now = LocalDateTime.now(clock);
        String token = generateToken();
        LocalDateTime expiresAt = now.plus(SESSION_TTL);
        sessionRepository.save(new AuthSession(account, hashToken(token), expiresAt));
        return new AuthResponse(token, "Bearer", expiresAt, toResponse(account));
    }

    @Transactional(readOnly = true)
    public Optional<AuthPrincipal> authenticate(String token) {
        LocalDateTime now = LocalDateTime.now(clock);
        return sessionRepository.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hashToken(token), now)
                .map(session -> new AuthPrincipal(session.getId(), session.getAccount().getId(),
                        session.getAccount().getEmail(), session.getAccount().getName()));
    }

    @Transactional
    public void logout(Long sessionId) {
        sessionRepository.findById(sessionId).ifPresent(session -> {
            if (session.getRevokedAt() == null) {
                session.setRevokedAt(LocalDateTime.now(clock));
            }
        });
    }

    @Transactional
    public MessageResponse requestPasswordReset(ForgotPasswordRequest request) {
        Optional<AuthAccount> accountResult = accountRepository.findByEmail(normalizeEmail(request.email()));
        if (accountResult.isEmpty()) {
            return new MessageResponse(RECOVERY_MESSAGE);
        }

        AuthAccount account = accountResult.get();
        LocalDateTime now = LocalDateTime.now(clock);
        List<PasswordResetToken> outstandingTokens = resetTokenRepository
                .findByAccount_IdAndUsedAtIsNull(account.getId());
        outstandingTokens.forEach(token -> token.setUsedAt(now));
        resetTokenRepository.saveAll(outstandingTokens);

        String token = generateToken();
        resetTokenRepository.save(new PasswordResetToken(account, hashToken(token), now.plus(RESET_TOKEN_TTL)));

        String resetLink = UriComponentsBuilder.fromUriString(passwordResetUrl)
                .queryParam("token", token)
                .build()
                .encode()
                .toUriString();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(emailFrom);
        message.setTo(account.getEmail());
        message.setSubject("Redefinição de senha");
        message.setText("Use o link a seguir para redefinir sua senha. O link expira em 30 minutos:\n" + resetLink);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            LOGGER.log(Level.WARNING, "Não foi possível enviar o e-mail de recuperação de senha.");
        }
        return new MessageResponse(RECOVERY_MESSAGE);
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        validatePasswordLength(request.password());
        LocalDateTime now = LocalDateTime.now(clock);
        PasswordResetToken resetToken = resetTokenRepository
                .findByTokenHashAndUsedAtIsNull(hashToken(request.token()))
                .filter(token -> token.getExpiresAt().isAfter(now))
                .orElseThrow(() -> new AuthException(HttpStatus.BAD_REQUEST,
                        "Token de redefinição inválido ou expirado"));

        AuthAccount account = resetToken.getAccount();
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        accountRepository.save(account);

        List<PasswordResetToken> outstandingTokens = resetTokenRepository
                .findByAccount_IdAndUsedAtIsNull(account.getId());
        outstandingTokens.forEach(token -> token.setUsedAt(now));
        resetTokenRepository.saveAll(outstandingTokens);

        List<AuthSession> activeSessions = sessionRepository.findByAccount_IdAndRevokedAtIsNull(account.getId());
        activeSessions.forEach(session -> session.setRevokedAt(now));
        sessionRepository.saveAll(activeSessions);
        return new MessageResponse("Senha redefinida com sucesso.");
    }

    private AuthAccountResponse toResponse(AuthAccount account) {
        return new AuthAccountResponse(account.getId(), account.getEmail(), account.getName());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "A senha deve ter no máximo 72 bytes UTF-8");
        }
    }

    private String generateToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível processar o token de autenticação", exception);
        }
    }
}