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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.championship.joinreal.auth.dto.LoginRequest;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSessionRepository;
import ru.championship.joinreal.jwt.JwtService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class AuthLoginIntegrationTest {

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
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ru.championship.joinreal.auth.client.UserClient userClient; // не используется в логине, но оставляем для единообразия

    private static final String TEST_EMAIL = "testuser@mail.com";
    private static final String TEST_PASSWORD = "StrongPass123";
    private Long testUserId;

    @BeforeEach
    void setUp() {
        String hashedPassword = passwordEncoder.encode(TEST_PASSWORD);
        AuthCredentials credentials = AuthCredentials.builder()
                .userId(999L)
                .email(TEST_EMAIL)
                .passwordHash(hashedPassword)
                .build();

        AuthCredentials saved = authCredentialsRepository.save(credentials);
        testUserId = saved.getUserId();
    }

    @AfterEach
    void cleanUp() {
        userSessionRepository.deleteAll();
        authCredentialsRepository.deleteAll();
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        LoginRequest request = createValidLoginRequest();

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty())
                .andExpect(jsonPath("$.access_token_lifetime").isNumber())
                .andExpect(jsonPath("$.refresh_token_lifetime").isNumber());

        assertThat(userSessionRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldContainCorrectClaimsInAccessToken() throws Exception {
        LoginRequest request = createValidLoginRequest();

        String responseJson = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String accessToken = objectMapper.readTree(responseJson).get("access_token").asText();

        assertThat(jwtService.extractUsername(accessToken)).isEqualTo(testUserId.toString());
        assertThat(jwtService.extractRoles(accessToken)).containsExactly("ROLE_USER");

        String emailFromToken = jwtService.extractClaim(accessToken, c -> (String) c.get("email"));
        assertThat(emailFromToken).isEqualTo(TEST_EMAIL);
    }

    @Test
    void shouldReturnUnauthorizedWhenPasswordIsWrong() throws Exception {
        LoginRequest request = createValidLoginRequest();
        request.setPassword("WrongPass123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Логин и пароль не совпадают"));
    }

    @Test
    void shouldReturnUnauthorizedWhenUserNotFound() throws Exception {
        LoginRequest request = createValidLoginRequest();
        request.setLogin("nonexistent@mail.com");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Логин и пароль не совпадают"));
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        LoginRequest request = createValidLoginRequest();
        request.setLogin("not-an-email");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenPasswordIsEmpty() throws Exception {
        LoginRequest request = createValidLoginRequest();
        request.setPassword("");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenLoginIsEmpty() throws Exception {
        LoginRequest request = createValidLoginRequest();
        request.setLogin("");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldCreateNewRefreshTokenOnLogin() throws Exception {
        LoginRequest request = createValidLoginRequest();

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        assertThat(userSessionRepository.findAll()).hasSize(1);
    }

    private LoginRequest createValidLoginRequest() {
        LoginRequest request = new LoginRequest();
        request.setLogin(TEST_EMAIL);
        request.setPassword(TEST_PASSWORD);
        return request;
    }
}