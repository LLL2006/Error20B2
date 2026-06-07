package com.ex02.repository;

import com.ex02.entity.Account;
import com.ex02.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);

    List<TokenSession> findAllByAccount(Account account);
}
