package ru.championship.joinreal.notification;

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
import ru.championship.joinreal.jwt.JwtService;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.model.NotificationData;
import ru.championship.joinreal.notification.model.NotificationType;
import ru.championship.joinreal.notification.repository.NotificationDataRepository;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class NotificationMarkAsReadIntegrationTest {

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
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationDataRepository notificationDataRepository;

    @Autowired
    private JwtService jwtService;

    private Long testUserId;
    private String testUserJwtToken;
    private Long notificationId;

    @BeforeEach
    void setUp() {
        testUserId = 100L;

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", testUserId);
        claims.put("email", "testuser@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));
        testUserJwtToken = jwtService.generateToken(claims, testUserId.toString(), 3600000);

        NotificationData data = NotificationData.builder()
                                                .eventId(123L)
                                                .eventName("Test Event")
                                                .comment("Some comment")
                                                .build();
        NotificationData savedData = notificationDataRepository.save(data);

        Notification notification = new Notification(
                testUserId,
                NotificationType.OPEN_EVENT,
                OffsetDateTime.now().minusHours(2),
                savedData
        );
        notification.setRead(false);

        Notification savedNotification = notificationRepository.save(notification);
        notificationId = savedNotification.getId();
    }

    @AfterEach
    void cleanUp() {
        notificationRepository.deleteAll();
        notificationDataRepository.deleteAll();
    }

    @Test
    void shouldMarkNotificationAsRead_Successfully() throws Exception {
        mockMvc.perform(post("/notifications/" + notificationId + "/read")
                        .header("Authorization", "Bearer " + testUserJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId))
                .andExpect(jsonPath("$.is_read").value(true))
                .andExpect(jsonPath("$.notification_type").value("OPEN_EVENT"));

        Notification updated = notificationRepository.findById(notificationId).orElseThrow();
        assertThat(updated.isRead()).isTrue();
    }

    @Test
    void shouldReturnOk_WhenNotificationAlreadyRead() throws Exception {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow();
        notification.setRead(true);
        notificationRepository.save(notification);

        mockMvc.perform(post("/notifications/" + notificationId + "/read")
                        .header("Authorization", "Bearer " + testUserJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_read").value(true));
    }

    @Test
    void shouldReturnNotFound_WhenNotificationDoesNotExist() throws Exception {
        mockMvc.perform(post("/notifications/999999/read")
                        .header("Authorization", "Bearer " + testUserJwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFound_WhenNotificationBelongsToAnotherUser() throws Exception {
        String anotherToken = generateJwtForUser(999L);

        mockMvc.perform(post("/notifications/" + notificationId + "/read")
                        .header("Authorization", "Bearer " + anotherToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnauthorized_WhenNoToken() throws Exception {
        mockMvc.perform(post("/notifications/" + notificationId + "/read"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorized_WhenInvalidToken() throws Exception {
        mockMvc.perform(post("/notifications/" + notificationId + "/read")
                        .header("Authorization", "Bearer invalid.token"))
                .andExpect(status().isUnauthorized());
    }

    private String generateJwtForUser(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", "user" + userId + "@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));
        return jwtService.generateToken(claims, userId.toString(), 3600000);
    }
}