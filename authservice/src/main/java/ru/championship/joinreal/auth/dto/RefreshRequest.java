package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for refreshing tokens")
public class RefreshRequest {
    @JsonProperty("refresh_token")
    @Schema(description = "The refresh token issued during login or registration", example = "550e8400-e29b-41d4-a716-446655440000")
    private String refreshToken;
}
