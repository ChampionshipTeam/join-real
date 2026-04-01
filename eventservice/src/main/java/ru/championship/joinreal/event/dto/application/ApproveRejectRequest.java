package ru.championship.joinreal.event.dto.application;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на одобрение или отклонение заявки")
public class ApproveRejectRequest {

    @JsonProperty("comment")
    @Schema(description = "Комментарий организатора (необязательно)",
            example = "Отлично, ждём тебя на мероприятии!", nullable = true)
    @Size(max = 500, message = "Комментарий не может быть длиннее 500 символов")
    private String comment;
}