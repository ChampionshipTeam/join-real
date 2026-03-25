package ru.championship.joinreal.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import ru.championship.joinreal.user.entity.AccessStatus;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    @NotBlank(message = "Nickname is mandatory")
    @Size(max = 100, message = "Nickname must be less than 100 characters")
    @JsonProperty("nickname")
    private String nickname;

    @JsonProperty("access_status")
    private AccessStatus accessStatus;

    @Size(max = 150, message = "City must be less than 150 characters")
    @JsonProperty("city")
    private String city;

    @JsonProperty("birth_date")
    private LocalDate birthDate;

    @Size(max = 30, message = "Phone number must be less than 30 characters")
    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("about_me")
    private String aboutMe;

    @JsonProperty("contact_details")
    private String contactDetails;
}
