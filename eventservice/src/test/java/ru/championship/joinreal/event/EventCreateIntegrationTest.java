package ru.championship.joinreal.event;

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
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.repository.EventRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class EventCreateIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.yaml");

        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9999");
        registry.add("spring.kafka.producer.bootstrap-servers", () -> "localhost:9999");
        registry.add("spring.kafka.admin.fail-fast", () -> "false");
        registry.add("spring.kafka.producer.retries", () -> "0");
        registry.add("spring.kafka.producer.request-timeout-ms", () -> "1000");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private JwtService jwtService;

    private Long userId;
    private String validToken;
    private String invalidToken;

    @BeforeEach
    void setUp() {
        userId = 100L;
        validToken = generateJwt(userId, "user@mail.com");
        invalidToken = "invalid.token.here";
    }

    @AfterEach
    void cleanUp() {
        eventRepository.deleteAll();
    }

    @Test
    void shouldCreateEventSuccessfully_WithAllFields() throws Exception {
        String request = """
                {
                    "title": "Турнир по футболу 5x5",
                    "description": "Открытый турнир для любителей",
                    "city": "Москва",
                    "event_date": "2026-05-20",
                    "start_time": "18:00",
                    "end_time_approx": "21:00",
                    "required_participants": 12,
                    "visibility": "PUBLIC",
                    "tags": ["футбол", "5x5", "любители"]
                }
                """;

        mockMvc.perform(post("/event")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Турнир по футболу 5x5"))
                .andExpect(jsonPath("$.owner_id").value(userId))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.visibility").value("PUBLIC"));

        Event saved = eventRepository.findById(eventRepository.findAll().get(0).getId()).orElseThrow();
        assertThat(saved.getOwnerId()).isEqualTo(userId);
        assertThat(saved.getStatus().name()).isEqualTo("OPEN");
        assertThat(saved.getTitle()).isEqualTo("Турнир по футболу 5x5");
    }

    @Test
    void shouldCreateEventSuccessfully_WithMinimalFields() throws Exception {
        String request = """
                {
                    "title": "Минимальное событие",
                    "city": "Санкт-Петербург",
                    "event_date": "2026-06-01",
                    "start_time": "19:00",
                    "required_participants": 8,
                    "visibility": "PUBLIC"
                }
                """;

        mockMvc.perform(post("/event")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequest_WhenRequiredFieldsMissing() throws Exception {
        String request = """
                {
                    "title": "Без города и даты"
                }
                """;

        mockMvc.perform(post("/event")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequest_WhenEventDateInPast() throws Exception {
        String request = """
                {
                    "title": "Событие в прошлом",
                    "city": "Москва",
                    "event_date": "2025-01-01",
                    "start_time": "18:00",
                    "required_participants": 10,
                    "visibility": "PUBLIC"
                }
                """;

        mockMvc.perform(post("/event")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorized_WhenNoTokenProvided() throws Exception {
        String request = "{}"; // не важно
        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_WhenInvalidToken() throws Exception {
        String request = "{}";
        mockMvc.perform(post("/event")
                        .header("Authorization", "Bearer " + invalidToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isUnauthorized());
    }

    private String generateJwt(Long userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        claims.put("roles", java.util.List.of("ROLE_USER"));
        return jwtService.generateToken(claims, userId.toString(), 3600_000L);
    }
}