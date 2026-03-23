package ru.championship.joinreal.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import ru.championship.joinreal.user.entity.AccessStatus;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    @NotBlank(message = "Nickname is mandatory")
    private String nickname;
    private AccessStatus accessStatus;
    private String city;
    private LocalDate birthDate;
    private String phoneNumber;
    private String aboutMe;
    private String contactDetails;
}
