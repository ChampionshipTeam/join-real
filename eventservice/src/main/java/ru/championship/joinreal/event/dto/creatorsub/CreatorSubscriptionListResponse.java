package ru.championship.joinreal.event.dto.creatorsub;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Schema(description = "Ответ со списком моих подписок на криэйторов")
public class CreatorSubscriptionListResponse {

    @JsonProperty("subscriptions")
    @Schema(description = "Список подписок",
            implementation = MyCreatorSubscriptionInfoDTO.class)
    private final List<MyCreatorSubscriptionInfoDTO> subscriptions;
}