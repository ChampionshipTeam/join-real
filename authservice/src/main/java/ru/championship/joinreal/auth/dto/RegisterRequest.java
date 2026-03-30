package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for user registration")
public class RegisterRequest {
    
    @NotBlank(message = "Login (email) cannot be empty")
    @Email(message = "Login must be a valid email address")
    @JsonProperty("login")
    @Schema(description = "User's email address", example = "newuser@example.com")
    private String login;

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z]).*$", message = "Password must contain at least one letter and one number")
    @JsonProperty("password")
    @Schema(description = "User's password (min 8 chars, at least one letter and one number)", example = "strongPassword123")
    private String password;

    @JsonProperty("user_info")
    @NotNull(message = "User info is required")
    @Valid
    @Schema(description = "Initial user profile information")
    private UserInfoDTO userInfo;
}
