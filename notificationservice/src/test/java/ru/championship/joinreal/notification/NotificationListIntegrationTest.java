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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class NotificationListIntegrationTest {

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

    @BeforeEach
    void setUp() {
        testUserId = 100L;

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", testUserId);
        claims.put("email", "testuser@mail.com");
        claims.put("roles", java.util.List.of("ROLE_USER"));
        testUserJwtToken = jwtService.generateToken(claims, testUserId.toString(), 3600000);

        createNotification(NotificationType.OPEN_EVENT, false);
        createNotification(NotificationType.PENDING_APPLICATION, false);
        createNotification(NotificationType.CLOSED_EVENT, true);
    }

    @AfterEach
    void cleanUp() {
        notificationRepository.deleteAll();
        notificationDataRepository.deleteAll();
    }

    @Test
    void shouldReturnAllNotifications_ByDefault() throws Exception {
        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + testUserJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void shouldReturnOnlyUnreadNotifications() throws Exception {
        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + testUserJwtToken)
                        .param("unread", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldLimitNumberOfNotifications_WithCountParam() throws Exception {
        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + testUserJwtToken)
                        .param("count", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnEmptyList_WhenUserHasNoNotifications() throws Exception {
        notificationRepository.deleteAll();

        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + testUserJwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnUnauthorized_WhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().isUnauthorized());
    }

    private void createNotification(NotificationType type, boolean isRead) {
        NotificationData data = NotificationData.builder()
                                                .eventId(100L)
                                                .eventName("Test Event")
                                                .build();
        NotificationData savedData = notificationDataRepository.save(data);

        Notification notification = new Notification(
                testUserId,
                type,
                OffsetDateTime.now().minusHours(1),
                savedData
        );
        notification.setRead(isRead);
        notificationRepository.save(notification);
    }
}