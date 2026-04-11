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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class ApplicationRejectIntegrationTest {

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
        registry.add("spring.kafka.producer.delivery-timeout-ms", () -> "2000");
        registry.add("spring.kafka.producer.max-block-ms", () -> "1000");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private ApplicationRepository applicationRepository;
    @Autowired
    private JwtService jwtService;

    private Long eventId;
    private Long organizerId;
    private Long applicantId;
    private Long applicationId;
    private String organizerToken;
    private String applicantToken;
    private String strangerToken;

    @BeforeEach
    void setUp() {
        Event event = Event.builder()
                .title("Test Tournament")
                .city("Moscow")
                .eventDate(LocalDate.now().plusDays(10))
                .startTime(LocalTime.of(18, 0))
                .requiredParticipants(10)
                .ownerId(200L)
                .visibility(Visibility.PUBLIC)
                .build();
        event = eventRepository.save(event);
        eventId = event.getId();
        organizerId = event.getOwnerId();

        applicantId = 300L;

        Application application = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.PENDING)
                .applicantComment("Хочу поучаствовать!")
                .build();
        application = applicationRepository.save(application);
        applicationId = application.getId();

        organizerToken = generateJwt(organizerId, "organizer@mail.com");
        applicantToken = generateJwt(applicantId, "applicant@mail.com");
        strangerToken = generateJwt(999L, "stranger@mail.com");
    }

    @AfterEach
    void cleanUp() {
        applicationRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    void shouldRejectApplicationSuccessfully_WithComment() throws Exception {
        String comment = "К сожалению, мест нет";

        mockMvc.perform(post("/application/" + applicationId + "/reject")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"" + comment + "\"}"))
                .andExpect(status().isOk());

        Application updated = applicationRepository.findById(applicationId).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(updated.getOrganizerComment()).isEqualTo(comment);
    }

    @Test
    void shouldRejectApplicationSuccessfully_WithoutComment() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/reject")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isOk());

        Application updated = applicationRepository.findById(applicationId).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.REJECTED);
        assertThat(updated.getOrganizerComment()).isNull();
    }

    @Test
    void shouldReturnForbidden_WhenNotOrganizer() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/reject")
                        .header("Authorization", "Bearer " + applicantToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnForbidden_WhenStrangerTriesToReject() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/reject")
                        .header("Authorization", "Bearer " + strangerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnNotFound_WhenApplicationDoesNotExist() throws Exception {
        mockMvc.perform(post("/application/999999/reject")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnauthorized_WhenNoTokenProvided() throws Exception {
        mockMvc.perform(post("/application/" + applicationId + "/reject"))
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