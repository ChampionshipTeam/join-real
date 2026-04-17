package ru.championship.joinreal.event.dto.ticket;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Ответ с токеном билета")
public class TicketResponse {
    @JsonProperty("token")
    @Schema(description = "JWT токен билета (срок действия 15 минут)")
    private String token;
}
