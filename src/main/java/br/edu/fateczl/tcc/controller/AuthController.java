package br.edu.fateczl.tcc.controller;

import br.edu.fateczl.tcc.dto.auth.AuthAccountResponse;
import br.edu.fateczl.tcc.dto.auth.AuthResponse;
import br.edu.fateczl.tcc.dto.auth.ForgotPasswordRequest;
import br.edu.fateczl.tcc.dto.auth.LoginRequest;
import br.edu.fateczl.tcc.dto.auth.MessageResponse;
import br.edu.fateczl.tcc.dto.auth.RegisterRequest;
import br.edu.fateczl.tcc.dto.auth.ResetPasswordRequest;
import br.edu.fateczl.tcc.service.auth.AuthPrincipal;
import br.edu.fateczl.tcc.service.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Cadastro, login e recuperação de senha")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar conta da equipe")
    public AuthAccountResponse register(@RequestBody @Valid RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sessão")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar a conta da sessão atual")
    @SecurityRequirement(name = "Bearer")
    public AuthAccountResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        return new AuthAccountResponse(principal.accountId(), principal.email(), principal.name());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Encerrar a sessão atual")
    @SecurityRequirement(name = "Bearer")
    public void logout(@AuthenticationPrincipal AuthPrincipal principal) {
        authService.logout(principal.sessionId());
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicitar e-mail de redefinição de senha")
    public MessageResponse forgotPassword(@RequestBody @Valid ForgotPasswordRequest request) {
        return authService.requestPasswordReset(request);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefinir senha com token recebido por e-mail")
    public MessageResponse resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}