package ru.championship.joinreal.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.auth.client.UserClient;
import ru.championship.joinreal.auth.dto.*;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.entity.UserSession;
import ru.championship.joinreal.auth.entity.UserSocialAccount;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSessionRepository;
import ru.championship.joinreal.auth.repository.UserSocialAccountRepository;
import ru.championship.joinreal.jwt.JwtService;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthCredentialsRepository repository;
    private final UserSessionRepository sessionRepository;
    private final UserSocialAccountRepository socialRepository;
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
    public Long registerExternalUser(String provider, String externalId, String email, String name) {
        // Если email пришел пустой, генерируем временный
        String effectiveEmail = (email != null && !email.isBlank()) ? email : (provider + "_" + externalId + "@no-email.com");

        // 1. Создание пользователя в UserService
        UserCreateRequest userCreateRequest = UserCreateRequest.builder()
                .nickname(name != null ? name : (provider + "_" + externalId))
                .build();

        Map<String, Object> userDto = userClient.createUser(
                "Bearer " + systemToken,
                userCreateRequest
        );
        
        if (userDto == null || userDto.get("id") == null) {
            throw new ServiceException("Failed to create user in UserService", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        Long userId = Long.valueOf(userDto.get("id").toString());

        // 2. Сохранение учетных данных (без пароля)
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(userId)
                .email(effectiveEmail)
                .passwordHash(null)
                .build();
        repository.save(credentials);

        // 3. Сохранение связки с соцсетью
        UserSocialAccount socialAccount = UserSocialAccount.builder()
                .userId(userId)
                .provider(provider)
                .externalId(externalId)
                .email(email)
                .build();
        socialRepository.save(socialAccount);

        return userId;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        // 0. Проверка на существование email
        if (repository.findByEmail(request.getLogin()).isPresent()) {
            throw new ServiceException("User with this email already exists", HttpStatus.CONFLICT);
        }

        // 1. Создание пользователя в UserService через Feign
        UserInfoDTO userInfo = request.getUserInfo();
        UserCreateRequest userCreateRequest = UserCreateRequest.builder()
                .nickname(userInfo.getNickname())
                .city(userInfo.getCity())
                .birthDate(userInfo.getBirthDate())
                .phoneNumber(userInfo.getPhoneNumber())
                .aboutMe(userInfo.getAboutMe())
                .contactDetails(userInfo.getContactDetails())
                .build();

        Map<String, Object> userDto = userClient.createUser(
                "Bearer " + systemToken,
                userCreateRequest
        );
        
        if (userDto == null || userDto.get("id") == null) {
            throw new ServiceException("Failed to create user in UserService", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        Long userId = Long.valueOf(userDto.get("id").toString());

        // 2. Сохранение учетных данных
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(userId)
                .email(request.getLogin())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        repository.save(credentials);

        // 3. Создание сессии
        String refreshToken = UUID.randomUUID().toString();
        UserSession session = UserSession.builder()
                .refreshToken(refreshToken)
                .userId(userId)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenLifetime))
                .build();
        sessionRepository.save(session);

        return generateTokenResponse(userId, request.getLogin(), refreshToken);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        AuthCredentials credentials = repository.findByEmail(request.getLogin())
                .orElseThrow(() -> new ServiceException("Логин и пароль не совпадают", HttpStatus.UNAUTHORIZED));

        if (!passwordEncoder.matches(request.getPassword(), credentials.getPasswordHash())) {
            throw new ServiceException("Логин и пароль не совпадают", HttpStatus.UNAUTHORIZED);
        }

        String refreshToken = UUID.randomUUID().toString();
        UserSession session = UserSession.builder()
                .refreshToken(refreshToken)
                .userId(credentials.getUserId())
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenLifetime))
                .build();
        sessionRepository.save(session);

        return generateTokenResponse(credentials.getUserId(), credentials.getEmail(), refreshToken);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        UserSession session = sessionRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new ServiceException("Invalid refresh token", HttpStatus.UNAUTHORIZED));

        if (session.getExpiryDate().isBefore(LocalDateTime.now())) {
            sessionRepository.delete(session);
            throw new ServiceException("Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        // Удаляем старую сессию (ротация)
        sessionRepository.delete(session);

        AuthCredentials credentials = repository.findById(session.getUserId())
                .orElseThrow(() -> new ServiceException("User credentials not found", HttpStatus.UNAUTHORIZED));

        String newRefreshToken = UUID.randomUUID().toString();
        UserSession newSession = UserSession.builder()
                .refreshToken(newRefreshToken)
                .userId(credentials.getUserId())
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenLifetime))
                .build();
        sessionRepository.save(newSession);

        return generateTokenResponse(credentials.getUserId(), credentials.getEmail(), newRefreshToken);
    }

    @Transactional
    public TokenResponse createTokenResponseForOAuth(Long userId, String email) {
        String refreshToken = UUID.randomUUID().toString();
        UserSession session = UserSession.builder()
                .refreshToken(refreshToken)
                .userId(userId)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenLifetime))
                .build();
        sessionRepository.save(session);

        return generateTokenResponse(userId, email, refreshToken);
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
