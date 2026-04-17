package ru.championship.joinreal.event.dto.ticket;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Запрос на верификацию билета")
public class VerifyTicketRequest {
    @NotBlank(message = "Token is required")
    @JsonProperty("token")
    @Schema(description = "JWT токен из QR-кода")
    private String token;
}
