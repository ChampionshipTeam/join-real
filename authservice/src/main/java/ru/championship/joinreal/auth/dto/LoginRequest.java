package ru.championship.joinreal.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Login cannot be empty")
    @Email(message = "Login must be a valid email address")
    private String login;
    
    @NotBlank(message = "Password cannot be empty")
    private String password;
}
