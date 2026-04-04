package ru.championship.joinreal.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.championship.joinreal.auth.dto.RefreshRequest;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.entity.UserSession;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSessionRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class AuthRefreshIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.yaml");
    }

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Autowired
    private AuthCredentialsRepository authCredentialsRepository;
    @Autowired
    private UserSessionRepository userSessionRepository;
    @Autowired
    private JwtService jwtService;

    private Long testUserId;
    private String validRefreshToken;

    @BeforeEach
    void setUp() {
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(555L)
                .email("refreshuser@mail.com")
                .passwordHash("$2a$10$dummyhash")
                .build();
        authCredentialsRepository.save(credentials);
        testUserId = credentials.getUserId();

        validRefreshToken = UUID.randomUUID().toString();
        UserSession session = UserSession.builder()
                .refreshToken(validRefreshToken)
                .userId(testUserId)
                .expiryDate(LocalDateTime.now().plusDays(30))
                .build();
        userSessionRepository.save(session);
    }

    @AfterEach
    void cleanUp() {
        userSessionRepository.deleteAll();
        authCredentialsRepository.deleteAll();
    }

    @Test
    void shouldRefreshSuccessfully_WithTokenRotation() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken(validRefreshToken);

        String responseJson = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty())
                .andExpect(jsonPath("$.access_token_lifetime").isNumber())
                .andExpect(jsonPath("$.refresh_token_lifetime").isNumber())
                .andReturn().getResponse().getContentAsString();

        String newRefreshToken = objectMapper.readTree(responseJson).get("refresh_token").asText();

        assertThat(userSessionRepository.findByRefreshToken(validRefreshToken)).isEmpty();
        assertThat(userSessionRepository.findByRefreshToken(newRefreshToken)).isPresent();
        assertThat(userSessionRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnUnauthorizedWhenRefreshTokenIsInvalid() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("invalid-token-123");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void shouldReturnUnauthorizedWhenRefreshTokenIsExpired() throws Exception {
        String expiredToken = UUID.randomUUID().toString();
        UserSession expiredSession = UserSession.builder()
                .refreshToken(expiredToken)
                .userId(testUserId)
                .expiryDate(LocalDateTime.now().minusMinutes(1))
                .build();
        userSessionRepository.saveAndFlush(expiredSession);

        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken(expiredToken);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Refresh token expired"));

        assertThat(userSessionRepository.findByRefreshToken(expiredToken)).isPresent();
    }

    @Test
    void shouldReturnUnauthorizedWhenRefreshTokenIsEmpty() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void shouldReturnUnauthorizedWhenRefreshTokenIsNull() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken(null);

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void shouldContainCorrectClaimsInNewAccessToken() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken(validRefreshToken);

        String responseJson = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String newAccessToken = objectMapper.readTree(responseJson).get("access_token").asText();

        assertThat(jwtService.extractUsername(newAccessToken)).isEqualTo(testUserId.toString());
        assertThat(jwtService.extractRoles(newAccessToken)).containsExactly("ROLE_USER");

        String emailFromToken = jwtService.extractClaim(newAccessToken, c -> (String) c.get("email"));
        assertThat(emailFromToken).isEqualTo("refreshuser@mail.com");
    }

    @Test
    void shouldIssueNewRefreshTokenOnEveryRefresh() throws Exception {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken(validRefreshToken);

        String firstResponse = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String firstNewToken = objectMapper.readTree(firstResponse).get("refresh_token").asText();

        request.setRefreshToken(firstNewToken);
        String secondResponse = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String secondNewToken = objectMapper.readTree(secondResponse).get("refresh_token").asText();

        assertThat(firstNewToken).isNotEqualTo(secondNewToken);
        assertThat(userSessionRepository.findAll()).hasSize(1);
    }
}