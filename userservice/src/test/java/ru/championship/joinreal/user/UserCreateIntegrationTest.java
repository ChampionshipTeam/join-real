package ru.championship.joinreal.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.AfterEach;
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
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.repository.UserRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class UserCreateIntegrationTest {

    private static final String INTERNAL_SYSTEM_TOKEN = "my_super_secret_system_token_123";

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
    private UserRepository userRepository;

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateUserSuccessfully_WithInternalToken() throws Exception {
        UserRequest request = createValidUserRequest();

        String responseJson = mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nickname").value("testuser"))
                .andExpect(jsonPath("$.access_status").value("UNBLOCKED"))
                .andExpect(jsonPath("$.city").value("Moscow"))
                .andExpect(jsonPath("$.birth_date").value("2000-01-01"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(responseJson).get("id").asLong();

        assertThat(userRepository.findById(createdId)).isPresent();
    }

    @Test
    void shouldReturnUnauthorized_WhenNoAuthorizationHeader() throws Exception {
        UserRequest request = createValidUserRequest();

        mockMvc.perform(post("/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_WhenWrongToken() throws Exception {
        UserRequest request = createValidUserRequest();

        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer wrong_token_123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnConflict_WhenNicknameAlreadyExists() throws Exception {
        UserRequest request = createValidUserRequest();

        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Nickname 'testuser' is already taken"));
    }

    @Test
    void shouldReturnBadRequest_WhenNicknameIsBlank() throws Exception {
        UserRequest request = createValidUserRequest();
        request.setNickname("   ");

        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_WhenNicknameIsTooLong() throws Exception {
        UserRequest request = createValidUserRequest();
        request.setNickname("a".repeat(101));

        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_WhenRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/user/create")
                        .header("Authorization", "Bearer " + INTERNAL_SYSTEM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    private UserRequest createValidUserRequest() {
        return UserRequest.builder()
                .nickname("testuser")
                .city("Moscow")
                .birthDate(LocalDate.of(2000, 1, 1))
                .phoneNumber("+79161234567")
                .aboutMe("Test user created via integration test")
                .contactDetails("@test_telegram")
                .build();
    }
}