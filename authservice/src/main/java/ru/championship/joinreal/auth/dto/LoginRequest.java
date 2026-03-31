package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request object for user login")
public class LoginRequest {
    @NotBlank(message = "Login cannot be empty")
    @Email(message = "Login must be a valid email address")
    @JsonProperty("login")
    @Schema(description = "User's email address", example = "user@example.com")
    private String login;
    
    @NotBlank(message = "Password cannot be empty")
    @JsonProperty("password")
    @Schema(description = "User's password", example = "strongPassword123")
    private String password;
}
