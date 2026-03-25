package ru.championship.joinreal.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import ru.championship.joinreal.user.entity.AccessStatus;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("nickname")
    private String nickname;

    @JsonProperty("access_status")
    private AccessStatus accessStatus;

    @JsonProperty("city")
    private String city;

    @JsonProperty("birth_date")
    private LocalDate birthDate;

    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("about_me")
    private String aboutMe;

    @JsonProperty("contact_details")
    private String contactDetails;
}
