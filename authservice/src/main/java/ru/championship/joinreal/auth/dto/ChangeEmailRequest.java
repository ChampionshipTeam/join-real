package ru.championship.joinreal.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request to change email")
public class ChangeEmailRequest {

    @Schema(description = "New email address", example = "newemail@example.com")
    @NotBlank(message = "New email cannot be empty")
    @Email(message = "Email should be valid")
    private String newEmail;
}
