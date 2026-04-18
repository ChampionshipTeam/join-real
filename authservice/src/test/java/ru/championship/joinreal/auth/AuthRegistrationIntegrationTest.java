package ru.championship.joinreal.auth;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.championship.joinreal.auth.client.UserClient;
import ru.championship.joinreal.auth.dto.RegisterRequest;
import ru.championship.joinreal.auth.dto.UserInfoDTO;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSessionRepository;
import ru.championship.joinreal.common.exception.ServiceException;



import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class AuthRegistrationIntegrationTest {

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
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Autowired
    private AuthCredentialsRepository authCredentialsRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @MockitoBean
    private UserClient userClient;


    @AfterEach
    void cleanUp() {
        userSessionRepository.deleteAll();
        authCredentialsRepository.deleteAll();
    }

    @Test
    void shouldRegisterSuccessfully() throws Exception {
        RegisterRequest request = createValidRequest();
        when(userClient.createUser(anyString(), any())).thenReturn(Map.of("id", 100L));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty())
                .andExpect(jsonPath("$.access_token_lifetime").isNumber())
                .andExpect(jsonPath("$.refresh_token_lifetime").isNumber());

        assertThat(authCredentialsRepository.findByEmail(request.getLogin())).isPresent();
        assertThat(userSessionRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnConflictWhenEmailExists() throws Exception {
        AuthCredentials existing = AuthCredentials.builder()
                .userId(99L)
                .email("existing@mail.com")
                .passwordHash("hashed")
                .build();
        authCredentialsRepository.save(existing);

        RegisterRequest request = createValidRequest();
        request.setLogin("existing@mail.com");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnBadRequestWhenPasswordIsInvalid() throws Exception {
        RegisterRequest request = createValidRequest();
        request.setPassword("weak");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        RegisterRequest request = createValidRequest();
        request.setLogin("not-an-email");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnInternalServerErrorWhenUserServiceReturnsNoId() throws Exception {
        RegisterRequest request = createValidRequest();
        when(userClient.createUser(anyString(), any())).thenReturn(Map.of());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void shouldReturnInternalServerErrorWhenUserServiceFails() throws Exception {
        RegisterRequest request = createValidRequest();
        when(userClient.createUser(anyString(), any()))
                .thenThrow(new ServiceException("User service internal error", HttpStatus.INTERNAL_SERVER_ERROR));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("User service internal error"));
    }


    private RegisterRequest createValidRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setLogin("newuser@mail.com");
        request.setPassword("StrongPass123");

        UserInfoDTO userInfo = UserInfoDTO.builder()
                .nickname("newuser")
                .city("Ryazan")
                .birthDate(LocalDate.of(2000, 1, 1))
                .phoneNumber("+79991234567")
                .aboutMe("QA & Java Backend")
                .contactDetails("@tg_link")
                .build();
        request.setUserInfo(userInfo);

        return request;
    }
}