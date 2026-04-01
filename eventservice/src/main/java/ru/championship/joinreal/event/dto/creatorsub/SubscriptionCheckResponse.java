package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Ответ на проверку наличия подписки")
public class SubscriptionCheckResponse {

    @JsonProperty("isSubscribed")
    @Schema(description = "Подписан ли текущий пользователь на указанного криэйтора",
            example = "true")
    private final boolean isSubscribed;
}