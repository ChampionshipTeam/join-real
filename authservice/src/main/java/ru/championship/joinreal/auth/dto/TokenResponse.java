package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("access_token_lifetime")
    private long accessTokenLifetime;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("refresh_token_lifetime")
    private long refreshTokenLifetime;
}
