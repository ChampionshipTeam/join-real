package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing access and refresh tokens")
public class TokenResponse {
    @JsonProperty("access_token")
    @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String accessToken;

    @JsonProperty("access_token_lifetime")
    @Schema(description = "Access token lifetime in seconds", example = "3600")
    private long accessTokenLifetime;

    @JsonProperty("refresh_token")
    @Schema(description = "Refresh token", example = "550e8400-e29b-41d4-a716-446655440000")
    private String refreshToken;

    @JsonProperty("refresh_token_lifetime")
    @Schema(description = "Refresh token lifetime in seconds", example = "2592000")
    private long refreshTokenLifetime;
}
