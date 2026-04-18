package ru.championship.joinreal.event;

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
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.EventRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class TicketGenerateIntegrationTest {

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
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private EventRepository eventRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private JwtService jwtService;

    private Long eventId;
    private Long applicantId;
    private Long applicationId;
    private String applicantToken;
    private String strangerToken;

    @BeforeEach
    void setUp() {
        Event event = Event.builder()
                .title("Test QR Event")
                .city("Moscow")
                .eventDate(LocalDate.now().plusDays(10))
                .startTime(LocalTime.of(18, 0))
                .requiredParticipants(10)
                .ownerId(200L)
                .visibility(Visibility.PUBLIC)
                .build();
        event = eventRepository.save(event);
        eventId = event.getId();

        applicantId = 300L;

        Application app = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.APPROVED)
                .applicantComment("Одобрено!")
                .build();
        app = applicationRepository.save(app);
        applicationId = app.getId();

        applicantToken = generateJwt(applicantId, "applicant@mail.com");
        strangerToken = generateJwt(999L, "stranger@mail.com");
    }

    @AfterEach
    void cleanUp() {
        applicationRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    void shouldGenerateTicketSuccessfully() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/ticket")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void shouldReturnForbidden_WhenUserIsNotApplicant() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/ticket")
                        .header("Authorization", "Bearer " + strangerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnBadRequest_WhenApplicationIsNotApproved() throws Exception {
        Application app = applicationRepository.findById(applicationId).orElseThrow();
        app.setStatus(ApplicationStatus.PENDING);
        applicationRepository.save(app);

        mockMvc.perform(post("/application/" + applicationId + "/ticket")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFound_WhenApplicationDoesNotExist() throws Exception {
        mockMvc.perform(post("/application/999999/ticket")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnauthorized_WhenNoToken() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/ticket"))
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