package br.edu.fateczl.tcc.repository.auth;

import br.edu.fateczl.tcc.domain.auth.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {

    Optional<AuthSession> findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(String tokenHash, LocalDateTime now);

    List<AuthSession> findByAccount_IdAndRevokedAtIsNull(Long accountId);
}