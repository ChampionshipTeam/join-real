package ru.championship.joinreal.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSessionRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class AuthMeIntegrationTest {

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

    @Autowired
    private AuthCredentialsRepository authCredentialsRepository;
    @Autowired
    private UserSessionRepository userSessionRepository;
    @Autowired
    private JwtService jwtService;

    private Long testUserId;
    private String validAccessToken;

    @BeforeEach
    void setUp() {
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(777L)
                .email("meuser@mail.com")
                .passwordHash("$2a$10$dummyhash")
                .build();
        authCredentialsRepository.save(credentials);
        testUserId = credentials.getUserId();

        Map<String, Object> claims = Map.of(
                "userId", testUserId,
                "email", "meuser@mail.com",
                "roles", java.util.List.of("ROLE_USER")
        );

        validAccessToken = jwtService.generateToken(claims, testUserId.toString(), 3600_000L);
    }

    @AfterEach
    void cleanUp() {
        userSessionRepository.deleteAll();
        authCredentialsRepository.deleteAll();
    }

    @Test
    void shouldReturnCurrentUserInfo_WithValidToken() throws Exception {
        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + validAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(testUserId))         
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
                .andExpect(jsonPath("$.roles").isArray());
    }

    @Test
    void shouldReturnUnauthorized_WhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_WhenTokenIsInvalid() throws Exception {
        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_WhenTokenIsExpired() throws Exception {
        Map<String, Object> claims = Map.of(
                "userId", testUserId,
                "email", "meuser@mail.com",
                "roles", java.util.List.of("ROLE_USER")
        );
        String expiredToken = jwtService.generateToken(claims, testUserId.toString(), -1000L);

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbidden_WhenUserHasNoUserRole() throws Exception {
        Map<String, Object> claims = Map.of(
                "userId", 999L,
                "email", "system@mail.com",
                "roles", java.util.List.of("ROLE_INTERNAL")
        );
        String internalToken = jwtService.generateToken(claims, "999", 3600_000L);

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + internalToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnCorrectRoles_WhenUserHasMultipleRoles() throws Exception {
        Map<String, Object> claims = Map.of(
                "userId", testUserId,
                "email", "meuser@mail.com",
                "roles", java.util.List.of("ROLE_USER", "ROLE_ADMIN")
        );
        String multiRoleToken = jwtService.generateToken(claims, testUserId.toString(), 3600_000L);

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + multiRoleToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.roles.length()").value(2))
                .andExpect(jsonPath("$.roles").value(org.hamcrest.Matchers.hasItems("ROLE_USER", "ROLE_ADMIN")));
    }
}