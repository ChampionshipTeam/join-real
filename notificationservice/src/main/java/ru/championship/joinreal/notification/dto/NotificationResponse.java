package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.championship.joinreal.notification.model.NotificationType;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
@JsonPropertyOrder({"id", "notification_type", "is_read", "target_user", "created_at", "data"})
public class NotificationResponse {

    @JsonProperty("id")
    @Schema(description = "Уникальный идентификатор уведомления", example = "1",
            accessMode = Schema.AccessMode.READ_ONLY)
    private long id;

    @JsonProperty("notification_type")
    @Schema(description = "Тип уведомления", example = "OPEN_EVENT", implementation = NotificationType.class,
            accessMode = Schema.AccessMode.READ_ONLY)
    private NotificationType notificationType;

    @JsonProperty("is_read")
    @Schema(description = "Флаг прочитано ли уведомление", example = "false",
            accessMode = Schema.AccessMode.READ_ONLY)
    private boolean isRead;

    @JsonProperty("target_user")
    @Schema(description = "Уникальный идентификатор пользователя, для которого предназначено уведомление",
            example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private long userId;

    @JsonProperty("created_at")
    @Schema(description = "Дата и время создания заявки в формате ISO 8601", example = "2024-03-15T10:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY)
    private OffsetDateTime createdAt;

    @JsonProperty("data")
    @Schema(description = "Дополнительная информация", example = "{\"event_id\": \"123\", \"event_name\": \"Футбол\"}",
    accessMode = Schema.AccessMode.READ_ONLY)
    private Map<String, String> data;
}
