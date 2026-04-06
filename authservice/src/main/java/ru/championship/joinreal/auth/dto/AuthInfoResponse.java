package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing current user's ID and roles")
public class AuthInfoResponse {
    @JsonProperty("user_id")
    @Schema(description = "Unique user ID", example = "1")
    private Long userId;

    @JsonProperty("email")
    @Schema(description = "User email address", example = "user@example.com")
    private String email;

    @JsonProperty("roles")
    @Schema(description = "List of user roles", example = "[\"ROLE_USER\"]")
    private List<String> roles;

    @JsonProperty("linked_providers")
    @Schema(description = "List of linked social providers", example = "[\"yandex\"]")
    private List<String> linkedProviders;
}
