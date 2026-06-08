package com.btvn.ss20ex5.service;

import com.btvn.ss20ex5.mdel.dto.AuthRequest;
import com.btvn.ss20ex5.mdel.dto.AuthResponse;
import com.btvn.ss20ex5.mdel.dto.RefreshTokenRequest;
import com.btvn.ss20ex5.mdel.dto.RegisterRequest;
import com.btvn.ss20ex5.mdel.entity.AuthSession;
import com.btvn.ss20ex5.mdel.entity.FanAccount;
import com.btvn.ss20ex5.repository.AuthSessionRepository;
import com.btvn.ss20ex5.repository.FanAccountRepository;
import com.btvn.ss20ex5.security.CustomFanDetails;
import com.btvn.ss20ex5.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final FanAccountRepository fanRepository;
    private final AuthSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(FanAccountRepository fanRepository, AuthSessionRepository sessionRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.fanRepository = fanRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public String register(RegisterRequest request) {
        FanAccount fan = new FanAccount();
        fan.setEmail(request.email());
        fan.setPassword(passwordEncoder.encode(request.password()));
        fan.setFullName(request.fullName());
        fan.setRole("ROLE_FAN");
        fanRepository.save(fan);
        return "Fan Account registered successfully";
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        FanAccount fan = fanRepository.findByEmail(request.email()).orElseThrow();
        CustomFanDetails userDetails = new CustomFanDetails(fan);

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        AuthSession session = new AuthSession();
        session.setFanAccount(fan);
        session.setRefreshTokenValue(refreshToken);
        session.setExpired(false);
        session.setRevoked(false);
        sessionRepository.save(session);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        AuthSession storedSession = sessionRepository.findByRefreshTokenValue(request.refreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh Token not found"));

        if (storedSession.isExpired() || storedSession.isRevoked()) {
            throw new RuntimeException("Token has been revoked or expired!");
        }

        CustomFanDetails userDetails = new CustomFanDetails(storedSession.getFanAccount());
        if (jwtService.isTokenValid(request.refreshToken(), userDetails)) {
            String newAccessToken = jwtService.generateAccessToken(userDetails);
            return new AuthResponse(newAccessToken, request.refreshToken());
        }
        throw new RuntimeException("Invalid Token");
    }

    public void logout() {
        CustomFanDetails userDetails = (CustomFanDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long fanId = userDetails.getFanAccount().getId();

        List<AuthSession> activeSessions = sessionRepository.findAllValidSessionsByFan(fanId);

        // Sử dụng Stream API duyệt qua toàn bộ session còn hiệu lực để revoke
        activeSessions.stream().forEach(session -> {
            session.setRevoked(true);
            session.setExpired(true);
        });
        sessionRepository.saveAll(activeSessions);

        SecurityContextHolder.clearContext();
    }
}