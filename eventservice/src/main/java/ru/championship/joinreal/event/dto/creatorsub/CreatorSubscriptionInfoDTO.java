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
    @Schema(description = "ID записи подписки",
            example = "42")
    private final Long id;

    @JsonProperty("userId")
    @Schema(description = "ID пользователя (creatorId при моих подписках, subscriberId при моих подписчиках)",
            example = "123")
    private final Long userId;

    @JsonProperty("createdAt")
    @Schema(description = "Дата создания подписки",
            example = "2026-04-01T12:00:00Z")
    private final Instant createdAt;
}