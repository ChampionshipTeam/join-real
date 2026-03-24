package ru.championship.joinreal.user.dto;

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
    private String nickname;
    private AccessStatus accessStatus;
    @Size(max = 150, message = "City must be less than 150 characters")
    private String city;
    private LocalDate birthDate;
    @Size(max = 30, message = "Phone number must be less than 30 characters")
    private String phoneNumber;
    private String aboutMe;
    private String contactDetails;
}
