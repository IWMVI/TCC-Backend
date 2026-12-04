package br.edu.fateczl.tcc.service.auth;

public record AuthPrincipal(Long sessionId, Long accountId, String email, String name) {
}