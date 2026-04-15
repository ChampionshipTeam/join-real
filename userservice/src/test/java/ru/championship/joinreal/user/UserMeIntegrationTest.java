package ru.championship.joinreal.user;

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
import ru.championship.joinreal.jwt.JwtService;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.entity.AccessStatus;
import ru.championship.joinreal.user.entity.User;
import ru.championship.joinreal.user.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class UserMeIntegrationTest {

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
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private Long currentUserId;
    private String currentUserJwtToken;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .nickname("me_user")
                .accessStatus(AccessStatus.UNBLOCKED)
                .city("Moscow")
                .birthDate(LocalDate.of(1997, 7, 20))
                .phoneNumber("+79161234567")
                .aboutMe("Original bio")
                .contactDetails("@me_tg")
                .build();

        user = userRepository.save(user);
        currentUserId = user.getId();

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", currentUserId);
        claims.put("email", "me_user@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));

        currentUserJwtToken = jwtService.generateToken(claims, currentUserId.toString(), 3600000);
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldReturnFullProfile_ForCurrentUser() throws Exception {
        mockMvc.perform(get("/user/me")
                        .header("Authorization", "Bearer " + currentUserJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(currentUserId))
                .andExpect(jsonPath("$.nickname").value("me_user"))
                .andExpect(jsonPath("$.phone_number").value("+79161234567"))
                .andExpect(jsonPath("$.contact_details").value("@me_tg"))
                .andExpect(jsonPath("$.about_me").value("Original bio"));
    }

    @Test
    void shouldUpdateMeSuccessfully() throws Exception {
        UserRequest request = UserRequest.builder()
                .nickname("new_me_nickname")
                .city("Saint Petersburg")
                .birthDate(LocalDate.of(1997, 7, 20))
                .build();

        mockMvc.perform(put("/user/me")
                        .header("Authorization", "Bearer " + currentUserJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("new_me_nickname"))
                .andExpect(jsonPath("$.city").value("Saint Petersburg"));
    }

    @Test
    void shouldReturnConflict_WhenNicknameAlreadyTaken_OnUpdateMe() throws Exception {
        User existing = User.builder()
                .nickname("taken_nickname")
                .accessStatus(AccessStatus.UNBLOCKED)
                .build();
        userRepository.save(existing);

        UserRequest request = UserRequest.builder()
                .nickname("taken_nickname")
                .build();

        mockMvc.perform(put("/user/me")
                        .header("Authorization", "Bearer " + currentUserJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Nickname 'taken_nickname' is already taken"));
    }

    @Test
    void shouldPatchMeSuccessfully() throws Exception {
        UserRequest request = UserRequest.builder()
                .nickname("me_user")
                .city("New City via PATCH")
                .aboutMe("Updated bio via PATCH")
                .contactDetails("@new_me_tg")
                .build();

        mockMvc.perform(patch("/user/me")
                        .header("Authorization", "Bearer " + currentUserJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("New City via PATCH"))
                .andExpect(jsonPath("$.about_me").value("Updated bio via PATCH"))
                .andExpect(jsonPath("$.contact_details").value("@new_me_tg"));
    }

    @Test
    void shouldReturnBadRequest_WhenNicknameIsBlank_OnPatchMe() throws Exception {
        UserRequest request = UserRequest.builder()
                .nickname("")
                .city("Some city")
                .build();

        mockMvc.perform(patch("/user/me")
                        .header("Authorization", "Bearer " + currentUserJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

}