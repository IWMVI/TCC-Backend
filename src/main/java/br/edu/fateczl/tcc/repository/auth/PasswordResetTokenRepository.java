package br.edu.fateczl.tcc.repository.auth;

import br.edu.fateczl.tcc.domain.auth.PasswordResetToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select token from PasswordResetToken token where token.tokenHash = :tokenHash and token.usedAt is null")
    Optional<PasswordResetToken> findByTokenHashAndUsedAtIsNull(@Param("tokenHash") String tokenHash);

    List<PasswordResetToken> findByAccount_IdAndUsedAtIsNull(Long accountId);
}