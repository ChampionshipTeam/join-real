package ru.championship.joinreal.event.dto.application;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Ответ со списком заявок на мероприятия")
public class ApplicationListResponse {

    @JsonProperty("applications")
    @Schema(description = "Список заявок с детальной информацией", implementation = ApplicationDTO.class)
    private List<ApplicationDTO> applications;
}