package ru.championship.joinreal.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating or updating a user profile")
public class UserRequest {
    @NotBlank(message = "Nickname is mandatory")
    @Size(max = 100, message = "Nickname must be less than 100 characters")
    @JsonProperty("nickname")
    @Schema(description = "Desired unique nickname", example = "john_doe", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nickname;

    @Size(max = 150, message = "City must be less than 150 characters")
    @JsonProperty("city")
    @Schema(description = "User's city of residence", example = "Moscow")
    private String city;

    @JsonProperty("birth_date")
    @Schema(description = "User's date of birth", example = "1990-01-01")
    private LocalDate birthDate;

    @Size(max = 30, message = "Phone number must be less than 30 characters")
    @JsonProperty("phone_number")
    @Schema(description = "User's phone number", example = "+79991234567")
    private String phoneNumber;

    @JsonProperty("about_me")
    @Schema(description = "Short biography or about me text")
    private String aboutMe;

    @JsonProperty("contact_details")
    @Schema(description = "Additional contact details", example = "Telegram: @john_doe")
    private String contactDetails;
}

