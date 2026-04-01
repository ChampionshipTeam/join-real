package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Schema(description = "Ответ со списком подписчиков текущего пользователя")
public class SubscriberListResponse {

    @JsonProperty("subscribers")
    @Schema(description = "Список подписчиков",
            implementation = CreatorSubscriptionInfoDTO.class)
    private final List<CreatorSubscriptionInfoDTO> subscribers;
}