package com.btvn.ss20ex5.repository;

import com.btvn.ss20ex5.mdel.entity.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FanAccountRepository extends JpaRepository<FanAccount, Long> {
    Optional<FanAccount> findByEmail(String email);
}