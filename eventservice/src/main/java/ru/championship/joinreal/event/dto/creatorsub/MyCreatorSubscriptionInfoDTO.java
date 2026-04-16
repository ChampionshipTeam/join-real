package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
@Schema(description = "Информация о моей подписке на криэйтора")
public class MyCreatorSubscriptionInfoDTO {

    @JsonProperty("creator_id")
    @Schema(description = "ID криэйтора", example = "123", accessMode = Schema.AccessMode.READ_ONLY)
    private final Long creatorId;

    @JsonProperty("created_at")
    @Schema(description = "Дата и время создания подписки (ISO 8601)", example = "2026-04-01T12:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
    private final Instant createdAt;
}