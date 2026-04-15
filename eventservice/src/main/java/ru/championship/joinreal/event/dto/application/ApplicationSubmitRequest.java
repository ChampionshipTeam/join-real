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
@Schema(description = "Запрос на подачу заявки на мероприятие")
public class ApplicationSubmitRequest {

    @JsonProperty("applicant_comment")
    @Schema(description = "Комментарий от заявителя (необязательно)", example = "С радостью приму участие! Готов в любое время.", nullable = true)
    @Size(max = 500, message = "Комментарий не может быть длиннее 500 символов")
    private String applicantComment;
}