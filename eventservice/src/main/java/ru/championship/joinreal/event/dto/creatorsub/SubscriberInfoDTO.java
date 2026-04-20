package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
@Schema(description = "Информация о подписчике")
public class SubscriberInfoDTO {

    @JsonProperty("userId")
    @Schema(description = "ID пользователя", example = "123", accessMode = Schema.AccessMode.READ_ONLY)
    private final Long userId;

    @JsonProperty("source")
    @Schema(description = "Источник подписки", example = "INTERNAL", accessMode = Schema.AccessMode.READ_ONLY)
    private final String source;

    @JsonProperty("createdAt")
    @Schema(description = "Дата и время создания подписки (ISO 8601)", example = "2026-04-01T12:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
    private final Instant createdAt;
}