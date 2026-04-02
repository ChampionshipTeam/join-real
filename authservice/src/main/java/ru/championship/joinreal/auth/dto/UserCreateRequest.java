package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object sent to User Service to create a profile")
public class UserCreateRequest {
    @JsonProperty("nickname")
    @Schema(description = "Desired unique nickname", example = "john_doe")
    private String nickname;

    @JsonProperty("city")
    @Schema(description = "User's city of residence", example = "Moscow")
    private String city;

    @JsonProperty("birth_date")
    @Schema(description = "User's date of birth", example = "1990-01-01")
    private LocalDate birthDate;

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
