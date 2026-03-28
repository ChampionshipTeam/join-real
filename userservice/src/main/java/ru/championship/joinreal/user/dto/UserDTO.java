package ru.championship.joinreal.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ru.championship.joinreal.user.entity.AccessStatus;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User profile data transfer object")
public class UserDTO {
    @JsonProperty("id")
    @Schema(description = "Unique identifier of the user", example = "1")
    private Long id;

    @JsonProperty("nickname")
    @Schema(description = "User's unique nickname", example = "john_doe")
    private String nickname;

    @JsonProperty("access_status")
    @Schema(description = "Current access status of the user", example = "UNBLOCKED")
    private AccessStatus accessStatus;

    @JsonProperty("city")
    @Schema(description = "City of residence", example = "Moscow")
    private String city;

    @JsonProperty("birth_date")
    @Schema(description = "Date of birth", example = "1990-01-01")
    private LocalDate birthDate;

    @JsonProperty("phone_number")
    @Schema(description = "Phone number (masked for public view)", example = "+79991234567")
    private String phoneNumber;

    @JsonProperty("about_me")
    @Schema(description = "User's bio or about me section")
    private String aboutMe;

    @JsonProperty("contact_details")
    @Schema(description = "Contact details (masked for public view)", example = "Telegram: @john_doe")
    private String contactDetails;
}
