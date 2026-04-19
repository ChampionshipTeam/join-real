package ru.championship.joinreal.event.dto.ticket;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Результат верификации билета")
public class VerifyTicketResponse {

    public enum VerificationStatus {
        SUCCESS,            // Билет валиден
        EXPIRED,            // Истек срок действия (15 мин)
        FORGED,             // Ошибка подписи (подделан)
        INVALID,            // Некорректный формат QR
        EVENT_MISMATCH      // Билет от другого события
    }

    @JsonProperty("status")
    @Schema(description = "Статус верификации")
    private VerificationStatus status;

    @JsonProperty("application_id")
    @Schema(description = "ID заявки (возвращается, если билет найден, даже если истёк)")
    private Long applicationId;

    @JsonProperty("event_id")
    @Schema(description = "ID события из билета")
    private Long eventId;
}
