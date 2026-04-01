package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import ru.championship.joinreal.notification.model.NotificationType;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
public class NotificationResponse {
    @JsonProperty("notification_type")
    private NotificationType notificationType;

    @JsonProperty("is_read")
    private boolean isRead;

    @JsonProperty("target_user")
    private long userId;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("data")
    private Map<String, String> data;
}
