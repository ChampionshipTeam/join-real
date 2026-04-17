package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Список уведомлений")
public class NotificationsListResponse {

    @JsonProperty("notifications")
    @Schema(description = "Список уведомлений")
    private List<NotificationResponse> notifications;
}
