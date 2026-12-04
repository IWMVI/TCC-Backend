package br.edu.fateczl.tcc.dto.auth;

import java.time.LocalDateTime;

public record AuthResponse(String accessToken, String tokenType, LocalDateTime expiresAt,
                           AuthAccountResponse account) {
}