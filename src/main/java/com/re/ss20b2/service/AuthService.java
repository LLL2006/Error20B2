package com.ex02.service;

import com.ex02.dto.request.LoginRequest;
import com.ex02.dto.request.LogoutRequest;
import com.ex02.dto.request.RefreshRequest;
import com.ex02.dto.response.AuthResponse;
import com.ex02.dto.response.MessageResponse;
import com.ex02.entity.Account;
import com.ex02.entity.TokenSession;
import com.ex02.repository.AccountRepository;
import com.ex02.repository.TokenSessionRepository;
import com.ex02.security.CustomUserDetails;
import com.ex02.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());

        CustomUserDetails userDetails = (CustomUserDetails) authenticationManager
                .authenticate(authenticationToken)
                .getPrincipal();

        Account account = userDetails.getAccount();
        String refreshToken = jwtService.generateRefreshToken(account);

        TokenSession tokenSession = new TokenSession();
        tokenSession.setAccount(account);
        tokenSession.setRefreshTokenValue(refreshToken);
        tokenSession.setRevoked(false);
        tokenSession.setExpired(false);
        TokenSession savedSession = tokenSessionRepository.save(tokenSession);

        String accessToken = jwtService.generateAccessToken(account, savedSession.getId());
        return new AuthResponse(accessToken, refreshToken, "Bearer");
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        if (!jwtService.isValidToken(request.getRefreshToken())) {
            throw new RuntimeException("Refresh token khong hop le");
        }

        TokenSession tokenSession = tokenSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .filter(session -> !Boolean.TRUE.equals(session.getRevoked()))
                .filter(session -> !Boolean.TRUE.equals(session.getExpired()))
                .orElseThrow(() -> new RuntimeException("Refresh token da het hieu luc"));

        Account account = accountRepository.findByUsername(jwtService.getUsernameFromToken(request.getRefreshToken()))
                .orElseThrow(() -> new RuntimeException("Khong tim thay tai khoan"));

        String accessToken = jwtService.generateAccessToken(account, tokenSession.getId());
        return new AuthResponse(accessToken, tokenSession.getRefreshTokenValue(), "Bearer");
    }

    @Transactional
    public MessageResponse logout(LogoutRequest request) {
        TokenSession currentSession = tokenSessionRepository.findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token khong ton tai"));

        tokenSessionRepository.findAllByAccount(currentSession.getAccount())
                .stream()
                .filter(session -> session.getRefreshTokenValue().equals(request.getRefreshToken()))
                .forEach(session -> session.setRevoked(true));

        return new MessageResponse("Dang xuat thanh cong");
    }
}
