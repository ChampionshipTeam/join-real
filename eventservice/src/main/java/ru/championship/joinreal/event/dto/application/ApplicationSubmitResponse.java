package ru.championship.joinreal.event.dto.application;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Ответ после успешной подачи заявки")
public class ApplicationSubmitResponse {

    @JsonProperty("id")
    @Schema(description = "Уникальный идентификатор созданной заявки", example = "12345", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
}