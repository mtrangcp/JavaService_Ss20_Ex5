package com.btvn.ss20ex5.repository;

import com.btvn.ss20ex5.mdel.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByRefreshTokenValue(String token);

    @Query("SELECT asess FROM AuthSession asess WHERE asess.fanAccount.id = :fanId AND (asess.isExpired = false OR asess.isRevoked = false)")
    List<AuthSession> findAllValidSessionsByFan(Long fanId);
}