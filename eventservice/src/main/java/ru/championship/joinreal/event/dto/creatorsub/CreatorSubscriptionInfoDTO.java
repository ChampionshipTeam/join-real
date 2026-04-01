package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
@Schema(description = "Информация о подписке на криэйтора")
public class CreatorSubscriptionInfoDTO {

    @JsonProperty("id")
    @Schema(description = "Уникальный идентификатор записи подписки",
            example = "42",
            accessMode = Schema.AccessMode.READ_ONLY)
    private final Long id;

    @JsonProperty("userId")
    @Schema(description = "ID пользователя (creatorId — при просмотре моих подписок, subscriberId — при просмотре моих подписчиков)",
            example = "123",
            accessMode = Schema.AccessMode.READ_ONLY)
    private final Long userId;

    @JsonProperty("createdAt")
    @Schema(description = "Дата и время создания подписки (ISO 8601)",
            example = "2026-04-01T12:00:00Z",
            accessMode = Schema.AccessMode.READ_ONLY)
    private final Instant createdAt;
}