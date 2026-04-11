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
public class UserByIdIntegrationTest {

    private static final String INTERNAL_TOKEN = "my_super_secret_system_token_123";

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

    private Long ownerId;
    private Long anotherUserId;
    private String ownerJwtToken;

    @BeforeEach
    void setUp() {
        // Создаём владельца
        User owner = User.builder()
                .nickname("owner_user")
                .accessStatus(AccessStatus.UNBLOCKED)
                .city("Moscow")
                .birthDate(LocalDate.of(1995, 5, 15))
                .phoneNumber("+79161234567")
                .aboutMe("I am the owner")
                .contactDetails("@owner_tg")
                .build();
        owner = userRepository.save(owner);
        ownerId = owner.getId();

        User another = User.builder()
                .nickname("another_user")
                .accessStatus(AccessStatus.UNBLOCKED)
                .city("SPb")
                .birthDate(LocalDate.of(1998, 3, 20))
                .build();
        another = userRepository.save(another);
        anotherUserId = another.getId();

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", ownerId);
        claims.put("email", "owner@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));

        ownerJwtToken = jwtService.generateToken(claims, ownerId.toString(), 3600000); // 1 час
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldReturnFullProfile_ForOwner() throws Exception {
        mockMvc.perform(get("/user/" + ownerId)
                        .header("Authorization", "Bearer " + ownerJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownerId))
                .andExpect(jsonPath("$.nickname").value("owner_user"))
                .andExpect(jsonPath("$.phone_number").value("+79161234567"))
                .andExpect(jsonPath("$.contact_details").value("@owner_tg"));
    }

    @Test
    void shouldReturnPublicProfile_ForAnotherUser() throws Exception {
        String anotherJwt = generateJwtForUser(anotherUserId);

        mockMvc.perform(get("/user/" + ownerId)
                        .header("Authorization", "Bearer " + anotherJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone_number").isEmpty())
                .andExpect(jsonPath("$.contact_details").isEmpty());
    }

    @Test
    void shouldReturnFullProfile_ForInternalToken() throws Exception {
        mockMvc.perform(get("/user/" + ownerId)
                        .header("Authorization", "Bearer " + INTERNAL_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone_number").value("+79161234567"))
                .andExpect(jsonPath("$.contact_details").value("@owner_tg"));
    }

    @Test
    void shouldReturnNotFound_WhenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/user/999999")
                        .header("Authorization", "Bearer " + ownerJwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateUserSuccessfully_AsOwner() throws Exception {
        UserRequest request = createUpdateRequest("new_nickname_owner");

        mockMvc.perform(put("/user/" + ownerId)
                        .header("Authorization", "Bearer " + ownerJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("new_nickname_owner"));
    }

    @Test
    void shouldUpdateUserSuccessfully_AsInternal() throws Exception {
        UserRequest request = createUpdateRequest("internal_updated");

        mockMvc.perform(put("/user/" + ownerId)
                        .header("Authorization", "Bearer " + INTERNAL_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnForbidden_WhenAnotherUserTriesToUpdate() throws Exception {
        String anotherJwt = generateJwtForUser(anotherUserId);
        UserRequest request = createUpdateRequest("hacker");

        mockMvc.perform(put("/user/" + ownerId)
                        .header("Authorization", "Bearer " + anotherJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldPatchUserSuccessfully_AsOwner() throws Exception {
        UserRequest request = UserRequest.builder()
                .nickname("owner_user")
                .city("New City Updated")
                .aboutMe("Updated bio via PATCH")
                .contactDetails("@new_contact")
                .build();

        mockMvc.perform(patch("/user/" + ownerId)
                        .header("Authorization", "Bearer " + ownerJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("New City Updated"))
                .andExpect(jsonPath("$.about_me").value("Updated bio via PATCH"))
                .andExpect(jsonPath("$.contact_details").value("@new_contact"));
    }

    @Test
    void shouldPatchUserSuccessfully_AsInternal() throws Exception {
        UserRequest request = UserRequest.builder()
                .nickname("owner_user")
                .city("Internal City Patched")
                .build();

        mockMvc.perform(patch("/user/" + ownerId)
                        .header("Authorization", "Bearer " + INTERNAL_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Internal City Patched"));
    }

    private UserRequest createUpdateRequest(String nickname) {
        return UserRequest.builder()
                .nickname(nickname)
                .city("Updated City")
                .birthDate(LocalDate.of(1995, 5, 15))
                .build();
    }

    private String generateJwtForUser(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", "user" + userId + "@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));
        return jwtService.generateToken(claims, userId.toString(), 3600000);
    }
}