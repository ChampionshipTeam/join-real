package ru.championship.joinreal.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.auth.client.UserClient;
import ru.championship.joinreal.auth.dto.*;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthCredentialsRepository repository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserClient userClient;

    @Value("${internal.system-token:system_secret}")
    private String systemToken;

    @Value("${jwt.access-expiration:3600}")
    private long accessTokenLifetime; // в секундах

    @Value("${jwt.refresh-expiration:2592000}")
    private long refreshTokenLifetime; // в секундах

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        // 0. Проверка на существование email
        if (repository.findByEmail(request.getLogin()).isPresent()) {
            throw new ServiceException("User with this email already exists", HttpStatus.CONFLICT);
        }

        // 1. Создание пользователя в UserService через Feign
        Map<String, Object> userDto = userClient.createUser(
                "Bearer " + systemToken,
                request.getUserInfo()
        );
        
        if (userDto == null || userDto.get("id") == null) {
            throw new ServiceException("Failed to create user in UserService", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        Long userId = Long.valueOf(userDto.get("id").toString());

        // 2. Сохранение учетных данных
        String refreshToken = UUID.randomUUID().toString();
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(userId)
                .email(request.getLogin())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .refreshToken(refreshToken)
                .build();
        repository.save(credentials);

        return generateTokenResponse(userId, request.getLogin(), refreshToken);
    }

    public TokenResponse login(LoginRequest request) {
        AuthCredentials credentials = repository.findByEmail(request.getLogin())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), credentials.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }

        String refreshToken = UUID.randomUUID().toString();
        credentials.setRefreshToken(refreshToken);
        repository.save(credentials);

        return generateTokenResponse(credentials.getUserId(), credentials.getEmail(), refreshToken);
    }

    public TokenResponse refresh(RefreshRequest request) {
        AuthCredentials credentials = repository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        String newRefreshToken = UUID.randomUUID().toString();
        credentials.setRefreshToken(newRefreshToken);
        repository.save(credentials);

        return generateTokenResponse(credentials.getUserId(), credentials.getEmail(), newRefreshToken);
    }

    private TokenResponse generateTokenResponse(Long userId, String email, String refreshToken) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("userId", userId);
        extraClaims.put("email", email);
        // Добавляем роль по умолчанию
        extraClaims.put("roles", java.util.List.of("ROLE_USER"));
        
        // Используем String.valueOf(userId) как subject (sub)
        String accessToken = jwtService.generateToken(extraClaims, String.valueOf(userId), accessTokenLifetime * 1000);
        
        return TokenResponse.builder()
                .accessToken(accessToken)
                .accessTokenLifetime(accessTokenLifetime)
                .refreshToken(refreshToken)
                .refreshTokenLifetime(refreshTokenLifetime)
                .build();
    }
}
